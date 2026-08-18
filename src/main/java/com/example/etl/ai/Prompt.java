package com.example.etl.ai;

public record Prompt(String contents) {
    public String getContents() {
        return contents;
    }
}
