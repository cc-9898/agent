package com.demo.medicalagent.service;

import com.demo.medicalagent.dto.CaseEvaluationRequest;
import com.demo.medicalagent.dto.LoraReasoningResult;
import com.demo.medicalagent.dto.SpringAiRiskPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class LoraReasoningService {

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model:qwen-plus}")
    private String modelName;

    public LoraReasoningResult score(CaseEvaluationRequest request, boolean incompleteModalities) {
        if (!StringUtils.hasText(apiKey)
                || "demo-key".equals(apiKey)
                || chatClientBuilderProvider.getIfAvailable() == null) {
            return localFallback(request, incompleteModalities, "heuristic-placeholder");
        }

        try {
            String prompt = buildPrompt(request, incompleteModalities);
            ChatClient chatClient = chatClientBuilderProvider.getObject().build();
            String content = chatClient.prompt().user(prompt).call().content();
            SpringAiRiskPayload payload = objectMapper.readValue(stripCodeFence(content), SpringAiRiskPayload.class);
            return LoraReasoningResult.builder()
                    .score(clamp(payload.getScore()))
                    .summary(payload.getSummary())
                    .advice(payload.getAdvice() == null ? List.of() : payload.getAdvice())
                    .source("spring-ai:" + modelName)
                    .fallbackUsed(false)
                    .build();
        } catch (Exception ex) {
            return localFallback(request, incompleteModalities, "heuristic-fallback-after-spring-ai-error");
        }
    }

    private LoraReasoningResult localFallback(CaseEvaluationRequest request, boolean incompleteModalities, String source) {
        String text = String.join(" ",
                safe(request.getAdmissionRecord()),
                safe(request.getCourseRecord()),
                safe(request.getCheckIndicators()));
        double score = 0.18;
        score += contains(text, "发热") ? 0.15 : 0;
        score += contains(text, "高热") ? 0.10 : 0;
        score += contains(text, "咳嗽") ? 0.12 : 0;
        score += contains(text, "咳痰") ? 0.08 : 0;
        score += contains(text, "呼吸困难") ? 0.18 : 0;
        score += contains(text, "白细胞升高") ? 0.10 : 0;
        score += contains(text, "c反应蛋白升高") ? 0.10 : 0;
        score += contains(text, "血氧下降") ? 0.15 : 0;
        if (incompleteModalities) {
            score -= 0.05;
        }
        score = clamp(score);

        return LoraReasoningResult.builder()
                .score(score)
                .source(source)
                .fallbackUsed(true)
                .summary(incompleteModalities
                        ? "当前模态不完整，已使用文本侧兜底模型做辅助评分。"
                        : "当前已使用文本侧临床推理链路生成辅助评分。")
                .advice(incompleteModalities
                        ? List.of("建议补充 CT 或更完整的检查信息，以提升评估可靠性。")
                        : List.of("建议结合影像与炎症指标综合判断，不要仅依赖单一模型结果。"))
                .build();
    }

    private String buildPrompt(CaseEvaluationRequest request, boolean incompleteModalities) {
        return """
                你是医学辅助风险评估模型，请基于下列病历信息输出 JSON，不要输出额外解释。
                你只能返回以下字段：
                {
                  "score": 0.0-1.0之间的小数,
                  "summary": "一句简短总结",
                  "advice": ["建议1", "建议2"]
                }
                任务要求：
                1. 输出肺炎相关风险评分，范围 0 到 1。
                2. 不得直接下诊断结论，只能做风险评估和就医建议。
                3. 如果模态不完整，请在 summary 或 advice 中明确提示结果仅供参考。

                模态完整性：%s
                CT 摘要：%s
                入院记录：%s
                病程记录：%s
                检查指标：%s
                """.formatted(
                incompleteModalities ? "不完整" : "完整",
                safe(request.getCtSummary()),
                safe(request.getAdmissionRecord()),
                safe(request.getCourseRecord()),
                safe(request.getCheckIndicators())
        );
    }

    private boolean contains(String text, String keyword) {
        return text.contains(keyword);
    }

    private String stripCodeFence(String content) {
        if (content == null) {
            return "{}";
        }
        return content.replace("```json", "").replace("```", "").trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private double clamp(double score) {
        double bounded = Math.max(0.05, Math.min(0.98, score));
        return Math.round(bounded * 100.0) / 100.0;
    }
}
