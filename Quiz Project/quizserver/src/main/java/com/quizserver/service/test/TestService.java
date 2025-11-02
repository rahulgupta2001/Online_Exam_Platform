package com.quizserver.service.test;

import com.quizserver.dto.*;

import java.util.List;

/**
 * Service API for quiz-related operations.
 * userId is part of SubmitTestDTO (sent in the JSON payload).
 */
public interface TestService {

    /* ───────────── Create / Update ───────────── */
    TestDTO createTest(TestDTO dto);
    QuestionDTO addQuestionInTest(QuestionDTO dto);

    /* ───────────── Fetch ───────────── */
    List<TestDTO> getAllTests();
    TestDetailsDTO getAllQuestionsByTest(Long id);

    /* ───────────── Submit ───────────── */
    TestResultDTO submitTest(SubmitTestDTO dto);  // ✅ updated

    /* ───────────── Results ───────────── */
    List<TestResultDTO> getAllTestResults();
    List<TestResultDTO> getAllTestResultsOfUser(Long userId);
}
