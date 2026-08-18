package com.example.etl.ai;

public class Generation {
    private final AssistantMessage output;

    public Generation(String content) {
        this.output = new AssistantMessage(content);
    }

    public AssistantMessage getOutput() {
        return output;
    }

    public static class AssistantMessage {
        private final String content;

        public AssistantMessage(String content) {
            this.content = content;
        }

        public String getContent() {
            return content;
        }
    }
}
