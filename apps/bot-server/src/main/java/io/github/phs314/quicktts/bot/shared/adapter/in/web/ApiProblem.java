package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public final class ApiProblem {

    private ApiProblem() {
    }

    public static ProblemDetail of(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty(ApiErrorCode.PROPERTY, code);
        return problem;
    }
}
