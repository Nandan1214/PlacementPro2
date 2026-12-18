package com.placementpro.service;

import com.placementpro.dto.*;
import com.placementpro.entity.Question;
import com.placementpro.entity.TestResult;
import com.placementpro.repository.QuestionRepository;
import com.placementpro.repository.ResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AptitudeService {

    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;

    public AptitudeService(
            QuestionRepository questionRepository,
            ResultRepository resultRepository) {

        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
    }

    public List<QuestionResponse> getQuestions(String topic) {

        return questionRepository
                .findByTopicIgnoreCase(topic)
                .stream()
                .map(q -> new QuestionResponse(
                        q.getId(),
                        q.getTopic(),
                        q.getQuestion(),
                        q.getOptionA(),
                        q.getOptionB(),
                        q.getOptionC(),
                        q.getOptionD()))
                .toList();
    }

    @Transactional
    public TestResultResponse submitTest(
            String username,
            TestSubmissionRequest request) {

        List<Question> questions = questionRepository
                .findByTopicIgnoreCase(request.topic());

        if (questions.isEmpty()) {
            throw new IllegalArgumentException(
                    "No questions available");
        }

        Set<Long> validIds = questions.stream()
                .map(Question::getId)
                .collect(Collectors.toSet());

        if (!validIds.containsAll(request.answers().keySet())) {
            throw new IllegalArgumentException(
                    "Invalid question IDs");
        }

        int score = 0;

        for (Question question : questions) {

            String answer = request.answers()
                    .get(question.getId());

            if (answer != null &&
                    question.getCorrectAnswer()
                            .equalsIgnoreCase(answer)) {
                score++;
            }
        }

        TestResult result = new TestResult();

        result.setUsername(username);
        result.setTopic(request.topic());
        result.setScore(score);
        result.setTotalQuestions(questions.size());

        return mapResult(resultRepository.save(result));
    }

    public List<TestResultResponse> getResults(
            String username) {

        return resultRepository
                .findByUsernameOrderBySubmittedAtDesc(username)
                .stream()
                .map(this::mapResult)
                .toList();
    }

    public Question addQuestion(QuestionRequest request) {

        Question question = new Question();

        mapQuestion(question, request);

        return questionRepository.save(question);
    }

    public Question updateQuestion(
            Long id, QuestionRequest request) {

        Question question = questionRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Question not found"));

        mapQuestion(question, request);

        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {

        questionRepository.deleteById(id);
    }

    private void mapQuestion(
            Question question, QuestionRequest request) {

        question.setTopic(request.topic());
        question.setQuestion(request.question());
        question.setOptionA(request.optionA());
        question.setOptionB(request.optionB());
        question.setOptionC(request.optionC());
        question.setOptionD(request.optionD());
        question.setCorrectAnswer(request.correctAnswer());
    }

    private TestResultResponse mapResult(TestResult result) {

        double percentage = result.getTotalQuestions() == 0
                ? 0
                : result.getScore() * 100.0
                  / result.getTotalQuestions();

        return new TestResultResponse(
                result.getId(),
                result.getUsername(),
                result.getTopic(),
                result.getScore(),
                result.getTotalQuestions(),
                percentage,
                result.getSubmittedAt());
    }
}