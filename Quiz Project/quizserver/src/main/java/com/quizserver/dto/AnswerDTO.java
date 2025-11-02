package com.quizserver.dto;

public class AnswerDTO {

    private Long   questionId;
    private String chosenOption;

    /* ─── Getters ─── */
    public Long getQuestionId() {
        return questionId;
    }

    public String getChosenOption() {
        return chosenOption;
    }

    /* ─── Setters ─── */
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public void setChosenOption(String chosenOption) {
        this.chosenOption = chosenOption;
    }
}
