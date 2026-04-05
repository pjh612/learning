package com.sky.learning.problem.api;

import com.sky.learning.problem.application.port.in.GetProblemHistoryUseCase;
import com.sky.learning.problem.application.port.in.GetRandomProblemUseCase;
import com.sky.learning.problem.application.port.in.SkipProblemUseCase;
import com.sky.learning.problem.application.port.in.SubmitAnswerUseCase;
import com.sky.learning.problem.api.exception.ErrorCodeHttpStatusMapper;
import com.sky.learning.problem.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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
    @DisplayName("랜덤 문제 조회 요청은 필수 필드가 없으면 검증 오류를 반환한다")
    void shouldReturnValidationErrorWhenRandomProblemRequestMissesRequiredField() throws Exception {
        mockMvc.perform(post("/api/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.detail").value("userId: must not be null"));

        verifyNoInteractions(getRandomProblemUseCase);
    }

    @Test
    @DisplayName("문제 스킵 요청은 음수 problem_id가 들어오면 검증 오류를 반환한다")
    void shouldReturnValidationErrorWhenSkipProblemRequestHasNegativeProblemId() throws Exception {
        mockMvc.perform(post("/api/problems/skip")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "chapter_id": 1,
                                  "user_id": 2,
                                  "problem_id": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(skipProblemUseCase);
    }

    @Test
    @DisplayName("문제 제출 요청은 객관식 답안 번호가 양수가 아니면 검증 오류를 반환한다")
    void shouldReturnValidationErrorWhenSubmitAnswerContainsNonPositiveChoiceNumber() throws Exception {
        mockMvc.perform(post("/api/problems/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "problem_id": 10,
                                  "user_id": 2,
                                  "multiple_choice_answers": [0]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(submitAnswerUseCase);
    }

    @Test
    @DisplayName("풀이 이력 조회 요청은 음수 problemId가 들어오면 검증 오류를 반환한다")
    void shouldReturnValidationErrorWhenProblemHistoryQueryHasNegativeProblemId() throws Exception {
        mockMvc.perform(get("/api/problems/history")
                        .param("userId", "1")
                        .param("problemId", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(getProblemHistoryUseCase);
    }
}
