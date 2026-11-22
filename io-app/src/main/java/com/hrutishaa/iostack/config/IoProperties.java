package com.hrutishaa.iostack.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "io")
public class IoProperties {

    private final Qa qa = new Qa();
    private final Llm llm = new Llm();

    public Qa getQa() {
        return qa;
    }

    public Llm getLlm() {
        return llm;
    }

    public static class Qa {
        private int windowMinutes = 120;
        private int maxItems = 200;
        private int maxContext = 8;

        public int getWindowMinutes() {
            return windowMinutes;
        }

        public void setWindowMinutes(int windowMinutes) {
            this.windowMinutes = windowMinutes;
        }

        public int getMaxItems() {
            return maxItems;
        }

        public void setMaxItems(int maxItems) {
            this.maxItems = maxItems;
        }

        public int getMaxContext() {
            return maxContext;
        }

        public void setMaxContext(int maxContext) {
            this.maxContext = maxContext;
        }
    }

    public static class Llm {
        private boolean enabled;
        private String baseUrl = "https://api.openai.com/v1";
        private String apiKey = "";
        private String model = "gpt-4o-mini";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }
}
