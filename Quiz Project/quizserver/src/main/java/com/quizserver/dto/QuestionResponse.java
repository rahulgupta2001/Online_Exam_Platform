package com.quizserver.dto;

import lombok.Data;

/**
 * Use this class only if you still post
 * `"responses": [ { "questionId": 1, "chosenOption": "A" } ]`.
 * Otherwise, switch to AnswerDTO everywhere.
 */
@Data
public class QuestionResponse {
    private Long   questionId;
    private String chosenOption;   // ✅ renamed for consistency

    /* Lombok’s @Data already generates:
       - getQuestionId / setQuestionId
       - getChosenOption / setChosenOption
       - toString, equals, hashCode */
}
