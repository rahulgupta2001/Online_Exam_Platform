package com.quizserver.service.test;

import com.quizserver.dto.*;
import com.quizserver.entities.*;
import com.quizserver.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TestServiceImpl implements TestService {

    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final TestResultRepository testResultRepository;
    private final UserRepository userRepository;

    public TestServiceImpl(
            TestRepository testRepository,
            QuestionRepository questionRepository,
            TestResultRepository testResultRepository,
            UserRepository userRepository) {
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
        this.testResultRepository = testResultRepository;
        this.userRepository = userRepository;
    }

    /* ───────────── Create / Update ───────────── */

    @Override
    public TestDTO createTest(TestDTO dto) {
        Test test = new Test();
        test.setTitle(dto.getTitle());
        test.setDescription(dto.getDescription());
        test.setTime(dto.getTime());
        return testRepository.save(test).getDto();
    }

    @Override
    public QuestionDTO addQuestionInTest(QuestionDTO dto) {
        Test test = testRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Test not found"));

        Question q = new Question();
        q.setTest(test);
        q.setQuestionText(dto.getQuestionText());
        q.setOptionA(dto.getOptionA());
        q.setOptionB(dto.getOptionB());
        q.setOptionC(dto.getOptionC());
        q.setOptionD(dto.getOptionD());
        q.setCorrectOption(dto.getCorrectOption());

        return questionRepository.save(q).getDto();
    }

    /* ───────────── Fetch ───────────── */

    @Override
    public List<TestDTO> getAllTests() {
        return testRepository.findAll().stream()
                .peek(t -> t.setTime(t.getTime() * t.getQuestions().size()))
                .map(Test::getDto)
                .collect(Collectors.toList());
    }

    @Override
    public TestDetailsDTO getAllQuestionsByTest(Long id) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Test not found"));

        TestDTO dto = test.getDto();
        dto.setTime(test.getTime() * test.getQuestions().size());

        TestDetailsDTO details = new TestDetailsDTO();
        details.setTestDTO(dto);
        details.setQuestions(
                test.getQuestions().stream()
                        .map(Question::getDto)
                        .collect(Collectors.toList()));
        return details;
    }

    /* ───────────── Submit ───────────── */

    @Override
    public TestResultDTO submitTest(SubmitTestDTO dto) {
        // 1. Validate IDs
        if (dto.getTestId() == null) {
            throw new IllegalArgumentException("Test ID is required");
        }
        if (dto.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        Test test = testRepository.findById(dto.getTestId())
                .orElseThrow(() -> new EntityNotFoundException("Test not found"));

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // 2. Evaluate answers
        int correct = 0;
        for (AnswerDTO ans : dto.getAnswers()) {
            Question q = questionRepository.findById(ans.getQuestionId())
                    .orElseThrow(() -> new EntityNotFoundException("Question not found"));
            if (q.getCorrectOption().equalsIgnoreCase(ans.getChosenOption())) {
                correct++;
            }
        }

        int total = test.getQuestions().size();
        double percent = (double) correct / total * 100.0;

        // 3. Save result
        TestResult result = new TestResult();
        result.setTest(test);
        result.setUser(user);
        result.setTotalQuestions(total);
        result.setCorrectAnswers(correct);
        result.setPercentage(percent);

        return testResultRepository.save(result).getDto();
    }

    /* ───────────── Results ───────────── */

    @Override
    public List<TestResultDTO> getAllTestResults() {
        return testResultRepository.findAll().stream()
                .map(TestResult::getDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TestResultDTO> getAllTestResultsOfUser(Long userId) {
        return testResultRepository.findAllByUserId(userId).stream()
                .map(TestResult::getDto)
                .collect(Collectors.toList());
    }
}
