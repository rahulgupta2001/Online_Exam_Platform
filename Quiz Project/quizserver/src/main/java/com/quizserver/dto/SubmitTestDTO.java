package com.quizserver.dto;

import java.util.List;

public class SubmitTestDTO {

    private Long testId;
    private Long userId;  // ✅ add this
    private List<AnswerDTO> answers;

    public Long getTestId() {
        return testId;
    }

    public void setTestId(Long testId) {
        this.testId = testId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<AnswerDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerDTO> answers) {
        this.answers = answers;
    }
}
