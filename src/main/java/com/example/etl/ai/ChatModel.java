package com.example.etl.ai;

public interface ChatModel {
    ChatResponse call(Prompt prompt);
}
