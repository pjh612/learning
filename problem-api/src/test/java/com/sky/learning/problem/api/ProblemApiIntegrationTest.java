package com.sky.learning.problem.api;

import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemChoiceEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProblemApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LearningUserJpaRepository learningUserRepository;

    @Autowired
    private ChapterJpaRepository chapterRepository;

    @Autowired
    private ProblemJpaRepository problemRepository;

    @Test
    @DisplayName("문제를 스킵한 직후 다음 랜덤 조회에서는 직전 스킵 문제가 제외된다")
    void shouldExcludeLastSkippedProblemWhenLoadingNextRandomProblem() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity firstProblem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));
        ProblemEntity secondProblem = saveMultipleChoiceProblem(chapter, "문제 2", List.of(2));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/skip")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": %d,
                                  "user_id": %d,
                                  "problem_id": %d
                                }
                                """.formatted(chapter.getId(), user.getId(), firstProblem.getId())))
                .andExpect(status().isNoContent());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": %d,
                                  "user_id": %d
                                }
                                """.formatted(chapter.getId(), user.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(secondProblem.getId()));
    }

    @Test
    @DisplayName("객관식 부분 정답 제출 후 풀이 이력에서 반올림된 정답률을 조회할 수 있다")
    void shouldReturnPartialResultAndRoundedCorrectRateInHistoryForMultipleChoiceAnswer() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1, 2));
        problem.initializeStatistics(30L, 20L);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "multiple_choice_answers": [1, 3]
                                }
                                """.formatted(problem.getId(), user.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer_status").value("PARTIAL"))
                .andExpect(jsonPath("$.problem_answer.answer_numbers[0]").value(1))
                .andExpect(jsonPath("$.problem_answer.answer_numbers[1]").value(2));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/problems/history")
                        .param("userId", user.getId().toString())
                        .param("problemId", problem.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer_status").value("PARTIAL"))
                .andExpect(jsonPath("$.problem_answer.answer_numbers[0]").value(1))
                .andExpect(jsonPath("$.problem_answer.answer_numbers[1]").value(2))
                .andExpect(jsonPath("$.user_answer.answer_numbers[0]").value(1))
                .andExpect(jsonPath("$.user_answer.answer_numbers[1]").value(3))
                .andExpect(jsonPath("$.answer_correct_rate").value(65));
    }

    @Test
    @DisplayName("더 이상 제공할 문제가 없으면 랜덤 조회는 404를 반환한다")
    void shouldReturnNotFoundWhenNoAvailableProblemExists() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "multiple_choice_answers": [1]
                                }
                                """.formatted(problem.getId(), user.getId())))
                .andExpect(status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": %d,
                                  "user_id": %d
                                }
                                """.formatted(chapter.getId(), user.getId())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NO_AVAILABLE_PROBLEM"));
    }

    @Test
    @DisplayName("이미 푼 문제는 다음 랜덤 조회에서 다시 제공되지 않는다")
    void shouldNotReturnSolvedProblemWhenAnotherUnsolvedProblemExists() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity solvedProblem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));
        ProblemEntity remainingProblem = saveMultipleChoiceProblem(chapter, "문제 2", List.of(2));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "multiple_choice_answers": [1]
                                }
                                """.formatted(solvedProblem.getId(), user.getId())))
                .andExpect(status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": %d,
                                  "user_id": %d
                                }
                                """.formatted(chapter.getId(), user.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(remainingProblem.getId()));
    }

    @Test
    @DisplayName("같은 사용자가 같은 문제를 다시 제출하면 409를 반환한다")
    void shouldReturnConflictWhenSubmittingSameProblemTwice() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "multiple_choice_answers": [1]
                                }
                                """.formatted(problem.getId(), user.getId())))
                .andExpect(status().isOk());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "multiple_choice_answers": [1]
                                }
                                """.formatted(problem.getId(), user.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PROBLEM_ALREADY_SUBMITTED"));
    }

    @Test
    @DisplayName("객관식 보기 범위를 벗어난 답안을 제출하면 400을 반환한다")
    void shouldReturnBadRequestWhenMultipleChoiceAnswerExceedsAvailableChoices() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "multiple_choice_answers": [66]
                                }
                                """.formatted(problem.getId(), user.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ANSWER"));
    }

    @Test
    @DisplayName("주관식 문제 제출 후 응답과 이력 조회에서 주관식 정답 형식을 반환한다")
    void shouldReturnSubjectiveAnswerShapeWhenSubmittingAndLoadingHistory() throws Exception {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveSubjectiveProblem(chapter, "문제 1", "JPA");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": %d,
                                  "user_id": %d,
                                  "subjective_answer": "jpa"
                                }
                                """.formatted(problem.getId(), user.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_type").value("SUBJECTIVE"))
                .andExpect(jsonPath("$.answer_status").value("CORRECT"))
                .andExpect(jsonPath("$.problem_answer.answer_text").value("JPA"))
                .andExpect(jsonPath("$.problem_answer.answer_numbers").doesNotExist());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/problems/history")
                        .param("userId", user.getId().toString())
                        .param("problemId", problem.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_type").value("SUBJECTIVE"))
                .andExpect(jsonPath("$.problem_answer.answer_text").value("JPA"))
                .andExpect(jsonPath("$.user_answer.answer_text").value("jpa"))
                .andExpect(jsonPath("$.problem_answer.answer_numbers").doesNotExist())
                .andExpect(jsonPath("$.user_answer.answer_numbers").doesNotExist());
    }

    private ProblemEntity saveMultipleChoiceProblem(ChapterEntity chapter, String content, List<Integer> answers) {
        return problemRepository.save(new ProblemEntity(
                chapter,
                ProblemType.MULTIPLE_CHOICE,
                content,
                content + " 해설",
                answers,
                null,
                List.of(
                        new ProblemChoiceEntity(1, "선지 1"),
                        new ProblemChoiceEntity(2, "선지 2"),
                        new ProblemChoiceEntity(3, "선지 3"),
                        new ProblemChoiceEntity(4, "선지 4"),
                        new ProblemChoiceEntity(5, "선지 5")
                )
        ));
    }

    private ProblemEntity saveSubjectiveProblem(ChapterEntity chapter, String content, String answer) {
        return problemRepository.save(new ProblemEntity(
                chapter,
                ProblemType.SUBJECTIVE,
                content,
                content + " 해설",
                null,
                answer,
                null
        ));
    }
}
