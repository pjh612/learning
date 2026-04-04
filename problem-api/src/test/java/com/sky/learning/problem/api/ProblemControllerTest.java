package com.sky.learning.problem.api;

import com.sky.learning.problem.application.dto.command.GetRandomProblemCommand;
import com.sky.learning.problem.application.dto.command.SkipProblemCommand;
import com.sky.learning.problem.application.dto.command.SubmitAnswerCommand;
import com.sky.learning.problem.application.port.in.GetProblemHistoryUseCase;
import com.sky.learning.problem.application.port.in.GetRandomProblemUseCase;
import com.sky.learning.problem.application.port.in.SkipProblemUseCase;
import com.sky.learning.problem.application.port.in.SubmitAnswerUseCase;
import com.sky.learning.problem.application.dto.query.GetProblemHistoryQuery;
import com.sky.learning.problem.application.dto.result.MultipleChoiceAnswerContentResult;
import com.sky.learning.problem.application.dto.result.ProblemHistoryResult;
import com.sky.learning.problem.application.dto.result.RandomMultipleChoiceProblemResult;
import com.sky.learning.problem.application.dto.result.SubjectiveAnswerContentResult;
import com.sky.learning.problem.application.dto.result.SubmitAnswerResult;
import com.sky.learning.problem.application.dto.result.ChoiceResult;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.api.exception.ErrorCodeHttpStatusMapper;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.refEq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProblemController.class)
@Import({GlobalExceptionHandler.class, ErrorCodeHttpStatusMapper.class})
class ProblemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetRandomProblemUseCase getRandomProblemUseCase;

    @MockitoBean
    private SkipProblemUseCase skipProblemUseCase;

    @MockitoBean
    private SubmitAnswerUseCase submitAnswerUseCase;

    @MockitoBean
    private GetProblemHistoryUseCase getProblemHistoryUseCase;

    @Test
    @DisplayName("랜덤 문제 조회 요청은 객관식 응답을 정상 반환한다")
    void shouldReturnMultipleChoiceResponseWhenGettingRandomProblem() throws Exception {
        given(getRandomProblemUseCase.getRandomProblem(new GetRandomProblemCommand(1L, 2L)))
                .willReturn(new RandomMultipleChoiceProblemResult(
                        10L,
                        1L,
                        ProblemType.MULTIPLE_CHOICE,
                        "문제 설명",
                        List.of(
                                new ChoiceResult(1, "선지 1"),
                                new ChoiceResult(2, "선지 2")
                        ),
                        67
                ));

        mockMvc.perform(post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": 1,
                                  "user_id": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(10))
                .andExpect(jsonPath("$.chapter_id").value(1))
                .andExpect(jsonPath("$.problem_type").value("MULTIPLE_CHOICE"))
                .andExpect(jsonPath("$.choices[0].choice_number").value(1))
                .andExpect(jsonPath("$.choices[0].content").value("선지 1"))
                .andExpect(jsonPath("$.answer_correct_rate").value(67));

        Mockito.verify(getRandomProblemUseCase).getRandomProblem(refEq(new GetRandomProblemCommand(1L, 2L)));
    }

    @Test
    @DisplayName("랜덤 문제 조회 요청은 주관식 응답을 정상 반환한다")
    void shouldReturnSubjectiveResponseWhenGettingRandomProblem() throws Exception {
        given(getRandomProblemUseCase.getRandomProblem(new GetRandomProblemCommand(1L, 2L)))
                .willReturn(new com.sky.learning.problem.application.dto.result.RandomSubjectiveProblemResult(
                        11L,
                        1L,
                        ProblemType.SUBJECTIVE,
                        "서술형 문제",
                        null
                ));

        mockMvc.perform(post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": 1,
                                  "user_id": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(11))
                .andExpect(jsonPath("$.problem_type").value("SUBJECTIVE"))
                .andExpect(jsonPath("$.content").value("서술형 문제"))
                .andExpect(jsonPath("$.choices").doesNotExist())
                .andExpect(jsonPath("$.answer_correct_rate").doesNotExist());
    }

    @Test
    @DisplayName("문제 스킵 요청은 204를 반환한다")
    void shouldReturnNoContentWhenSkippingProblem() throws Exception {
        mockMvc.perform(post("/api/problems/skip")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": 3,
                                  "user_id": 4,
                                  "problem_id": 5
                                }
                                """))
                .andExpect(status().isNoContent());

        Mockito.verify(skipProblemUseCase).skipProblem(refEq(new SkipProblemCommand(3L, 4L, 5L)));
    }

    @Test
    @DisplayName("문제 제출 요청은 채점 결과 응답을 반환한다")
    void shouldReturnSubmitAnswerResponseWhenSubmittingAnswer() throws Exception {
        given(submitAnswerUseCase.submitAnswer(new SubmitAnswerCommand(2L, 10L, List.of(1, 3), null)))
                .willReturn(new SubmitAnswerResult(
                        10L,
                        ProblemType.MULTIPLE_CHOICE,
                        AnswerStatus.PARTIAL,
                        "해설",
                        new MultipleChoiceAnswerContentResult(List.of(1, 2))
                ));

        mockMvc.perform(post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": 10,
                                  "user_id": 2,
                                  "multiple_choice_answers": [1, 3]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(10))
                .andExpect(jsonPath("$.problem_type").value("MULTIPLE_CHOICE"))
                .andExpect(jsonPath("$.answer_status").value("PARTIAL"))
                .andExpect(jsonPath("$.problem_answer.answer_numbers[0]").value(1))
                .andExpect(jsonPath("$.problem_answer.answer_numbers[1]").value(2));

        Mockito.verify(submitAnswerUseCase).submitAnswer(refEq(new SubmitAnswerCommand(2L, 10L, List.of(1, 3), null)));
    }

    @Test
    @DisplayName("주관식 문제 제출 요청은 주관식 정답 형식 응답을 반환한다")
    void shouldReturnSubjectiveSubmitAnswerResponseWhenSubmittingSubjectiveAnswer() throws Exception {
        given(submitAnswerUseCase.submitAnswer(new SubmitAnswerCommand(2L, 10L, null, "JPA")))
                .willReturn(new SubmitAnswerResult(
                        10L,
                        ProblemType.SUBJECTIVE,
                        AnswerStatus.CORRECT,
                        "해설",
                        new SubjectiveAnswerContentResult("JPA")
                ));

        mockMvc.perform(post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": 10,
                                  "user_id": 2,
                                  "subjective_answer": "JPA"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(10))
                .andExpect(jsonPath("$.problem_type").value("SUBJECTIVE"))
                .andExpect(jsonPath("$.answer_status").value("CORRECT"))
                .andExpect(jsonPath("$.problem_answer.answer_text").value("JPA"))
                .andExpect(jsonPath("$.problem_answer.answer_numbers").doesNotExist());

        Mockito.verify(submitAnswerUseCase).submitAnswer(refEq(new SubmitAnswerCommand(2L, 10L, null, "JPA")));
    }

    @Test
    @DisplayName("풀이 이력 조회 요청은 상세 응답을 반환한다")
    void shouldReturnProblemHistoryResponseWhenGettingProblemHistory() throws Exception {
        given(getProblemHistoryUseCase.getProblemHistory(new GetProblemHistoryQuery(7L, 11L)))
                .willReturn(new ProblemHistoryResult(
                        11L,
                        ProblemType.SUBJECTIVE,
                        AnswerStatus.CORRECT,
                        "해설",
                        new SubjectiveAnswerContentResult("정답"),
                        new SubjectiveAnswerContentResult("정답"),
                        null
                ));

        mockMvc.perform(get("/api/problems/history")
                        .param("userId", "7")
                        .param("problemId", "11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problem_id").value(11))
                .andExpect(jsonPath("$.problem_type").value("SUBJECTIVE"))
                .andExpect(jsonPath("$.answer_status").value("CORRECT"))
                .andExpect(jsonPath("$.problem_answer.answer_text").value("정답"))
                .andExpect(jsonPath("$.user_answer.answer_text").value("정답"))
                .andExpect(jsonPath("$.answer_correct_rate").doesNotExist());

        Mockito.verify(getProblemHistoryUseCase).getProblemHistory(refEq(new GetProblemHistoryQuery(7L, 11L)));
    }

    @Test
    @DisplayName("유스케이스가 비즈니스 예외를 던지면 표준 에러 응답으로 변환한다")
    void shouldReturnBusinessErrorResponseWhenUseCaseThrowsException() throws Exception {
        given(submitAnswerUseCase.submitAnswer(new SubmitAnswerCommand(2L, 10L, List.of(1), null)))
                .willThrow(new ConflictException(ErrorCode.PROBLEM_ALREADY_SUBMITTED, "이미 제출한 문제입니다."));

        mockMvc.perform(post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": 10,
                                  "user_id": 2,
                                  "multiple_choice_answers": [1]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("이미 제출한 문제입니다."))
                .andExpect(jsonPath("$.instance").value("/api/problems/submit"))
                .andExpect(jsonPath("$.code").value("PROBLEM_ALREADY_SUBMITTED"));
    }

    @Test
    @DisplayName("필수 필드가 없으면 요청 검증 오류 응답을 반환한다")
    void shouldReturnValidationErrorWhenRequiredFieldIsMissing() throws Exception {
        mockMvc.perform(post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("userId: must not be null"))
                .andExpect(jsonPath("$.instance").value("/api/problems/random"))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(getRandomProblemUseCase);
    }
}
