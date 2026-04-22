package com.demo.medicalagent.service;

import com.demo.medicalagent.model.RiskLevel;
import com.demo.medicalagent.model.TaskContext;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ReviewAgent {

    public void review(TaskContext context) {
        double finalScore = context.getFinalScore();
        if (finalScore >= 0.7) {
            context.setRiskLevel(RiskLevel.HIGH);
            context.setHumanReviewRequired(true);
        } else if (finalScore >= 0.35) {
            context.setRiskLevel(RiskLevel.MEDIUM);
            context.setHumanReviewRequired(false);
        } else {
            context.setRiskLevel(RiskLevel.LOW);
            context.setHumanReviewRequired(false);
        }

        List<String> advice = new ArrayList<>();
        if (!context.isModalityComplete()) {
            advice.add("当前输入模态不完整，评分仅供辅助参考，可能影响判断准确性。");
        }

        switch (context.getRiskLevel()) {
            case LOW -> {
                context.setSummary("当前结果偏低风险，可继续观察症状变化，并结合真实医生意见进行判断。");
                advice.add("若持续发热、咳嗽加重或出现呼吸困难，请及时线下就医。");
                advice.add("本结果仅用于辅助评估，不能替代医生诊断。");
            }
            case MEDIUM -> {
                context.setSummary("当前结果为中风险，建议结合医生阅片和感染指标进一步确认。");
                advice.add("建议尽快完善检查，并结合医生进行进一步评估。");
                advice.add("下一阶段会在中风险场景接入 Agentic RAG 二次审查与知识增强。");
            }
            case HIGH -> {
                context.setSummary("当前结果提示高风险，需要尽快联系医生或前往医院进一步检查处理。");
                advice.add("请尽快线下就医，由专业医生结合 CT、检验指标和临床表现综合判断。");
                advice.add("高风险结果应触发人工介入，本系统后续版本将接入 MCP 邮件预警和记录归档。");
            }
        }

        if (context.getWarnings() != null && !context.getWarnings().isEmpty()) {
            advice.addAll(context.getWarnings());
        }

        context.setAdvice(advice);
    }
}
