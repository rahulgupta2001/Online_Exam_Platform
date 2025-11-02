package com.quizserver.controller;

import com.quizserver.dto.*;
import com.quizserver.service.test.TestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
@CrossOrigin("*")
public class TestController {

    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }

    /* ───────────── Create / Update ───────────── */

    @PostMapping
    public ResponseEntity<TestDTO> createTest(@RequestBody TestDTO dto) {
        return ResponseEntity.ok(testService.createTest(dto));
    }

    @PostMapping("/question")
    public ResponseEntity<QuestionDTO> addQuestion(@RequestBody QuestionDTO dto) {
        return ResponseEntity.ok(testService.addQuestionInTest(dto));
    }

    /* ───────────── Read ───────────── */

    @GetMapping
    public ResponseEntity<?> getAllTests() {
        return ResponseEntity.ok(testService.getAllTests());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestions(@PathVariable Long id) {
        return ResponseEntity.ok(testService.getAllQuestionsByTest(id));
    }

    /* ───────────── Submit Test ───────────── */


    /* TestController.java */

    @PostMapping("/submit-test")
    public ResponseEntity<TestResultDTO> submitTest(@RequestBody SubmitTestDTO dto) {

        // 🔎 quick sanity‑check
        System.out.println("SubmitTestDTO received: "        +
                "testId=" + dto.getTestId() + ", " +
                "userId=" + dto.getUserId());

        /* you can keep any extra logic here … */

        TestResultDTO result = testService.submitTest(dto);
        return ResponseEntity.ok(result);
    }





    /* ───────────── Results ───────────── */

    @GetMapping("/test-result")
    public ResponseEntity<?> getAllTestResults() {
        return ResponseEntity.ok(testService.getAllTestResults());
    }

    @GetMapping("/test-result/{id}")
    public ResponseEntity<?> getUserResults(@PathVariable Long id) {
        return ResponseEntity.ok(testService.getAllTestResultsOfUser(id));
    }
}
