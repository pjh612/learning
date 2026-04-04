package com.sky.learning.problem.application.dto.result;

import com.sky.learning.problem.domain.model.vo.AnswerContent;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceAnswerContent;
import com.sky.learning.problem.domain.model.vo.SubjectiveAnswerContent;

public sealed interface AnswerContentResult permits MultipleChoiceAnswerContentResult, SubjectiveAnswerContentResult {

    static AnswerContentResult from(AnswerContent answerContent) {
        return switch (answerContent) {
            case MultipleChoiceAnswerContent multipleChoiceAnswerContent ->
                    new MultipleChoiceAnswerContentResult(multipleChoiceAnswerContent.answerNumbers());
            case SubjectiveAnswerContent subjectiveAnswerContent ->
                    new SubjectiveAnswerContentResult(subjectiveAnswerContent.answerText());
        };
    }
}
