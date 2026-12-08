package com.rohankale.documind_ai.dto;

public class AskQuestionRequest {

    private String question;

    public AskQuestionRequest() {
    }

    public AskQuestionRequest(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
