package com.demo.medicalagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "medical-agent")
public class MedicalAgentProperties {

    private final PythonSanitizer pythonSanitizer = new PythonSanitizer();
    private final Multimodal multimodal = new Multimodal();
    private final Scoring scoring = new Scoring();

    @Data
    public static class PythonSanitizer {
        private boolean enabled = false;
        private String command = "python";
        private String scriptPath = "";
        private int timeoutSeconds = 10;
    }

    @Data
    public static class Multimodal {
        private String endpoint = "";
        private int timeoutSeconds = 20;
    }

    @Data
    public static class Scoring {
        private double multimodalWeight = 0.7;
        private double loraWeight = 0.3;
    }
}
