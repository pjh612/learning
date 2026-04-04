package com.sky.learning.problem.api.response;

import com.sky.learning.problem.application.dto.result.AnswerContentResult;
import com.sky.learning.problem.application.dto.result.MultipleChoiceAnswerContentResult;
import com.sky.learning.problem.application.dto.result.SubjectiveAnswerContentResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "AnswerContentResponse",
        description = "정답 또는 사용자 답안 표현",
        oneOf = {MultipleChoiceAnswerContentResponse.class, SubjectiveAnswerContentResponse.class}
)
public sealed interface AnswerContentResponse permits MultipleChoiceAnswerContentResponse, SubjectiveAnswerContentResponse {

    static AnswerContentResponse from(AnswerContentResult result) {
        return switch (result) {
            case MultipleChoiceAnswerContentResult multipleChoiceAnswerContentResult ->
                    new MultipleChoiceAnswerContentResponse(multipleChoiceAnswerContentResult.answerNumbers());
            case SubjectiveAnswerContentResult subjectiveAnswerContentResult ->
                    new SubjectiveAnswerContentResponse(subjectiveAnswerContentResult.answerText());
        };
    }
}
