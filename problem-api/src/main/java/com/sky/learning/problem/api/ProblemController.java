package com.sky.learning.problem.api;

import com.sky.learning.problem.application.dto.query.GetProblemHistoryQuery;
import com.sky.learning.problem.application.port.in.GetProblemHistoryUseCase;
import com.sky.learning.problem.application.port.in.GetRandomProblemUseCase;
import com.sky.learning.problem.application.port.in.SkipProblemUseCase;
import com.sky.learning.problem.application.port.in.SubmitAnswerUseCase;
import com.sky.learning.problem.api.docs.ProblemApiSpecification;
import com.sky.learning.problem.api.request.RandomProblemRequest;
import com.sky.learning.problem.api.request.SkipProblemRequest;
import com.sky.learning.problem.api.request.SubmitAnswerRequest;
import com.sky.learning.problem.api.response.ProblemHistoryResponse;
import com.sky.learning.problem.api.response.RandomProblemResponse;
import com.sky.learning.problem.api.response.SubmitAnswerResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/problems")
@Validated
public class ProblemController implements ProblemApiSpecification {

    private final GetRandomProblemUseCase getRandomProblemUseCase;
    private final SkipProblemUseCase skipProblemUseCase;
    private final SubmitAnswerUseCase submitAnswerUseCase;
    private final GetProblemHistoryUseCase getProblemHistoryUseCase;

    public ProblemController(GetRandomProblemUseCase getRandomProblemUseCase, SkipProblemUseCase skipProblemUseCase,
                             SubmitAnswerUseCase submitAnswerUseCase, GetProblemHistoryUseCase getProblemHistoryUseCase) {
        this.getRandomProblemUseCase = getRandomProblemUseCase;
        this.skipProblemUseCase = skipProblemUseCase;
        this.submitAnswerUseCase = submitAnswerUseCase;
        this.getProblemHistoryUseCase = getProblemHistoryUseCase;
    }

    @PostMapping("/random")
    public ResponseEntity<RandomProblemResponse> getRandomProblem(@Valid @RequestBody RandomProblemRequest request) {
        return ResponseEntity.ok(RandomProblemResponse.from(getRandomProblemUseCase.getRandomProblem(request.toCommand())));
    }

    @PostMapping("/skip")
    public ResponseEntity<Void> skipProblem(@Valid @RequestBody SkipProblemRequest request) {
        skipProblemUseCase.skipProblem(request.toCommand());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/submit")
    public ResponseEntity<SubmitAnswerResponse> submitAnswer(@Valid @RequestBody SubmitAnswerRequest request) {
        return ResponseEntity.ok(SubmitAnswerResponse.from(submitAnswerUseCase.submitAnswer(request.toCommand())));
    }

    @GetMapping("/history")
    public ResponseEntity<ProblemHistoryResponse> getProblemHistory(
            @RequestParam @Positive Long userId,
            @RequestParam @Positive Long problemId
    ) {
        return ResponseEntity.ok(ProblemHistoryResponse.from(
                getProblemHistoryUseCase.getProblemHistory(new GetProblemHistoryQuery(userId, problemId))
        ));
    }
}
