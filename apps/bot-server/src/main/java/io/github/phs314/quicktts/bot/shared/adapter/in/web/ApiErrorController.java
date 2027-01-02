package io.github.phs314.quicktts.bot.shared.adapter.in.web;

import io.github.phs314.quicktts.api.ApiErrorCode;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.net.URISyntaxException;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 필터에서 난 실패는 컨트롤러에 닿기 전이라 {@link ApiExceptionHandler} 가 잡지 못하고 서블릿 컨테이너가 이 경로로 넘긴다.
 * 여기서도 같은 오류 응답 모양으로 답한다. 원인은 컨테이너가 로그에 남긴다.
 */
@Hidden
@RestController
class ApiErrorController implements ErrorController {

    @RequestMapping("/error")
    ResponseEntity<ProblemDetail> error(HttpServletRequest request) {
        HttpStatus status = statusOf(request);
        ProblemDetail problem = status.is4xxClientError()
                ? ApiProblem.of(status, ApiErrorCode.INVALID_REQUEST, "요청 모양이 틀렸습니다.")
                : ApiProblem.of(status, ApiErrorCode.UNEXPECTED_FAILURE, "봇 서버가 요청을 처리하지 못했습니다.");
        problem.setInstance(failedPathOf(request));
        return ResponseEntity.status(status).body(problem);
    }

    private static HttpStatus statusOf(HttpServletRequest request) {
        HttpStatus status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) instanceof Integer code
                ? HttpStatus.resolve(code)
                : null;
        return status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /** 방화벽이 막은 주소는 {@code //} 처럼 URI 로 읽을 수 없는 것도 있다. 그때는 비워 둔다. */
    private static URI failedPathOf(HttpServletRequest request) {
        try {
            return new URI(String.valueOf(request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI)));
        } catch (URISyntaxException e) {
            return null;
        }
    }
}
