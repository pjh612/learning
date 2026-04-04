package com.sky.learning.problem.api.docs;

import com.sky.learning.problem.api.request.RandomProblemRequest;
import com.sky.learning.problem.api.request.SkipProblemRequest;
import com.sky.learning.problem.api.request.SubmitAnswerRequest;
import com.sky.learning.problem.api.response.ProblemHistoryResponse;
import com.sky.learning.problem.api.response.RandomProblemResponse;
import com.sky.learning.problem.api.response.SubmitAnswerResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Problem", description = "단원별 문제 풀이 및 풀이 이력 조회 API")
public interface ProblemApiSpecification {

    @Operation(
            summary = "랜덤 문제 조회",
            description = "사용자가 아직 풀지 않은 문제 중 1개를 랜덤으로 조회합니다. 직전에 스킵한 문제는 바로 다음 조회에서 제외됩니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "랜덤 문제 조회 요청",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RandomProblemRequest.class),
                            examples = @ExampleObject(
                                    name = "random-problem-request",
                                    summary = "랜덤 문제 조회 예시",
                                    value = """
                                            {
                                              "chapter_id": 1,
                                              "user_id": 1
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "랜덤 문제 조회 성공",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RandomProblemResponse.class))),
            @ApiResponse(responseCode = "404", description = "더 이상 제공할 문제가 없음",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "400", description = "요청 검증 실패",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<RandomProblemResponse> getRandomProblem(@Valid @RequestBody RandomProblemRequest request);

    @Operation(
            summary = "문제 스킵",
            description = "현재 문제를 풀지 않고 같은 단원 내 다음 랜덤 문제 조회 대상에서 직전 1회 제외되도록 표시합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "문제 스킵 요청",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SkipProblemRequest.class),
                            examples = @ExampleObject(
                                    name = "skip-problem-request",
                                    summary = "문제 스킵 예시",
                                    value = """
                                            {
                                              "chapter_id": 1,
                                              "user_id": 1,
                                              "problem_id": 10
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "문제 스킵 성공"),
            @ApiResponse(responseCode = "404", description = "문제 또는 단원을 찾을 수 없음",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "이미 제출한 문제는 스킵할 수 없음",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "400", description = "요청 검증 실패",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<Void> skipProblem(@Valid @RequestBody SkipProblemRequest request);

    @Operation(
            summary = "문제 제출",
            description = "객관식 또는 주관식 답안을 제출하고 채점 결과와 해설을 즉시 반환합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "문제 제출 요청",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SubmitAnswerRequest.class),
                            examples = {
                                    @ExampleObject(
                                            name = "submit-multiple-choice-answer-request",
                                            summary = "객관식 제출 예시",
                                            value = """
                                                    {
                                                      "problem_id": 1,
                                                      "user_id": 1,
                                                      "multiple_choice_answers": [1, 3]
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "submit-subjective-answer-request",
                                            summary = "주관식 제출 예시",
                                            value = """
                                                    {
                                                      "problem_id": 3,
                                                      "user_id": 1,
                                                      "subjective_answer": "JPA"
                                                    }
                                                    """
                                    )
                            }
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "문제 제출 성공",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SubmitAnswerResponse.class))),
            @ApiResponse(responseCode = "404", description = "사용자 또는 문제를 찾을 수 없음",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "이미 제출한 문제",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "400", description = "요청 검증 실패",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<SubmitAnswerResponse> submitAnswer(@Valid @RequestBody SubmitAnswerRequest request);

    @Operation(
            summary = "풀이 이력 상세 조회",
            description = "사용자가 특정 문제에 제출했던 답안, 채점 결과, 정답, 해설, 정답률을 조회합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "풀이 이력 조회 성공",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProblemHistoryResponse.class))),
            @ApiResponse(responseCode = "404", description = "풀이 이력 또는 사용자/문제를 찾을 수 없음",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "400", description = "요청 검증 실패",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    ResponseEntity<ProblemHistoryResponse> getProblemHistory(
            @Parameter(description = "사용자 ID", example = "1")
            @RequestParam @Positive Long userId,
            @Parameter(description = "문제 ID", example = "3")
            @RequestParam @Positive Long problemId
    );
}
