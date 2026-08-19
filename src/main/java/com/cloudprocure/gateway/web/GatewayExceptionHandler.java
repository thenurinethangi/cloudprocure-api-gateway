package com.cloudprocure.gateway.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.net.URI;
import java.time.Instant;

@RestControllerAdvice
public class GatewayExceptionHandler {
    @ExceptionHandler({HttpServerErrorException.class, ResourceAccessException.class})
    public ProblemDetail downstreamUnavailable(RuntimeException exception, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "The requested backend service is temporarily unavailable");
        problem.setTitle("Service unavailable");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        String requestId = request.getHeader(RequestIdFilter.HEADER);
        if (requestId != null) problem.setProperty("requestId", requestId);
        return problem;
    }
}
