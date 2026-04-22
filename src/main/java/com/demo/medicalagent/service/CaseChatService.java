package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseChatResponse;
import com.demo.medicalagent.model.CaseSession;
import com.demo.medicalagent.model.ChatTurn;
import com.demo.medicalagent.model.TaskContext;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CaseChatService {

    private final CaseSessionStore caseSessionStore;
    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model:qwen-plus}")
    private String modelName;

    public CaseChatResponse chat(String caseId, String message) {
        CaseSession session = caseSessionStore.find(caseId)
                .orElseThrow(() -> new IllegalArgumentException("caseId not found: " + caseId));

        String answer;
        String source;
        if (!StringUtils.hasText(apiKey)
                || "demo-key".equals(apiKey)
                || chatClientBuilderProvider.getIfAvailable() == null) {
            answer = localFallback(session.getTaskContext(), message);
            source = "local-chat-fallback";
        } else {
            try {
                answer = chatWithModel(session, message);
                source = "spring-ai:" + modelName;
            } catch (Exception ex) {
                answer = localFallback(session.getTaskContext(), message);
                source = "local-chat-fallback-after-model-error";
            }
        }

        session.getChatHistory().add(new ChatTurn("user", message));
        session.getChatHistory().add(new ChatTurn("assistant", answer));

        return CaseChatResponse.builder()
                .caseId(caseId)
                .answer(answer)
                .source(source)
                .turnCount(session.getChatHistory().size())
                .build();
    }

    private String chatWithModel(CaseSession session, String message) {
        TaskContext context = session.getTaskContext();
        String history = session.getChatHistory().stream()
                .map(turn -> turn.getRole() + ": " + turn.getContent())
                .collect(Collectors.joining("\n"));

        String systemPrompt = """
                你是一名医学辅助问诊助手，服务于肺炎风险评估场景。
                你的职责：
                1. 基于已有病例评估结果回答用户追问。
                2. 只能做风险解释、症状梳理、注意事项和就医建议。
                3. 不得替代医生诊断，不得给出确定性治疗方案。
                4. 如果当前结果是高风险，必须明确建议尽快线下就医。
                5. 回复风格要温和、清晰、简洁。

                当前病例摘要：
                - 风险等级：%s
                - 最终评分：%.2f
                - 摘要：%s
                - 现有建议：%s
                - 模态完整：%s
                """.formatted(
                context.getRiskLevel(),
                context.getFinalScore(),
                context.getSummary(),
                String.join("；", context.getAdvice()),
                context.isModalityComplete() ? "是" : "否"
        );

        String userPrompt = """
                这是当前对话历史：
                %s

                用户最新问题：
                %s
                """.formatted(history, message);

        ChatClient chatClient = chatClientBuilderProvider.getObject().build();
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();
    }

    private String localFallback(TaskContext context, String message) {
        StringBuilder answer = new StringBuilder();
        answer.append("当前评估结果为").append(mapRiskLabel(context)).append("，");
        answer.append(context.getSummary());

        if (context.getRiskLevel() == com.demo.medicalagent.model.RiskLevel.HIGH) {
            answer.append(" 由于属于高风险，请尽快到医院就诊，由医生结合 CT、检验指标和临床表现进一步判断。");
        } else if (message.contains("注意") || message.contains("怎么做")) {
            answer.append(" 目前建议：").append(String.join("；", context.getAdvice()));
        } else if (message.contains("为什么") || message.contains("原因")) {
            answer.append(" 当前系统主要依据 CT 摘要、病程记录、入院记录和检查指标中的风险信号进行综合评估。");
        } else {
            answer.append(" 这只是辅助问诊结果，不能替代医生诊断。如症状加重，请及时线下就医。");
        }

        return answer.toString();
    }

    private String mapRiskLabel(TaskContext context) {
        return switch (context.getRiskLevel()) {
            case HIGH -> "高风险";
            case MEDIUM -> "中风险";
            case LOW -> "低风险";
        };
    }
}
