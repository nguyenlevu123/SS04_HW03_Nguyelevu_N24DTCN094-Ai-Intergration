package com.example.etl.ai;

public class ChatResponse {
    private final Generation generation;

    public ChatResponse(String content) {
        this.generation = new Generation(content);
    }

    public Generation getResult() {
        return generation;
    }
}
