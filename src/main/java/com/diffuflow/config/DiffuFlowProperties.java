package com.diffuflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "diffuflow")
public class DiffuFlowProperties {

    private final Queue queue = new Queue();
    private final Gpu gpu = new Gpu();
    private final Ollama ollama = new Ollama();
    private final Comfy comfy = new Comfy();
    private final Wallet wallet = new Wallet();

    public Queue getQueue() {
        return queue;
    }

    public Gpu getGpu() {
        return gpu;
    }

    public Ollama getOllama() {
        return ollama;
    }

    public Comfy getComfy() {
        return comfy;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public static class Queue {
        private String zsetKey = "diffuflow:tasks:priority";

        public String getZsetKey() {
            return zsetKey;
        }

        public void setZsetKey(String zsetKey) {
            this.zsetKey = zsetKey;
        }
    }

    public static class Gpu {
        private String semaphoreName = "diffuflow:gpu:slots";
        private int maxConcurrent = 2;

        public String getSemaphoreName() {
            return semaphoreName;
        }

        public void setSemaphoreName(String semaphoreName) {
            this.semaphoreName = semaphoreName;
        }

        public int getMaxConcurrent() {
            return maxConcurrent;
        }

        public void setMaxConcurrent(int maxConcurrent) {
            this.maxConcurrent = maxConcurrent;
        }
    }

    public static class Ollama {
        private String baseUrl = "http://localhost:11434";
        private String translateModel = "llama3.2";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getTranslateModel() {
            return translateModel;
        }

        public void setTranslateModel(String translateModel) {
            this.translateModel = translateModel;
        }
    }

    public static class Comfy {
        private String baseUrl = "http://localhost:8188";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Wallet {
        private long defaultBalanceCents = 100_000L;

        public long getDefaultBalanceCents() {
            return defaultBalanceCents;
        }

        public void setDefaultBalanceCents(long defaultBalanceCents) {
            this.defaultBalanceCents = defaultBalanceCents;
        }
    }
}
