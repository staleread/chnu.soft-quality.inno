package edu.chnu.ratushniak.controller;

import edu.chnu.ratushniak.model.dto.response.ApiResponse;
import edu.chnu.ratushniak.model.dto.response.BaseMetaData;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns every error into the unified {@link ApiResponse} with a matching HTTP status. */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  /** All Spring MVC exceptions (bad JSON, wrong parameter type, unknown route etc.) end up here. */
  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    var response = super.handleExceptionInternal(ex, body, headers, status, request);

    if (response == null) {
      return null;
    }

    var message =
        response.getBody() instanceof ProblemDetail problem
            ? problem.getDetail()
            : "Request failed";

    return ResponseEntity.status(response.getStatusCode())
        .headers(response.getHeaders())
        .body(error(response.getStatusCode(), message));
  }

  /** Names every invalid field, so the client knows what to fix. */
  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    var message =
        ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .sorted()
            .collect(Collectors.joining("; "));

    return ResponseEntity.status(status).headers(headers).body(error(status, message));
  }

  /** Same as above, for constraints on request parameters. */
  @Override
  protected ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    var message =
        ex.getParameterValidationResults().stream()
            .flatMap(result ->
                result.getResolvableErrors().stream()
                    .map(error ->
                        result.getMethodParameter().getParameterName()
                            + ": "
                            + error.getDefaultMessage()))
            .sorted()
            .collect(Collectors.joining("; "));

    return ResponseEntity.status(status).headers(headers).body(error(status, message));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<BaseMetaData, Void>> handleUnexpected(Exception ex) {
    log.error("Unexpected error", ex);
    var status = HttpStatus.INTERNAL_SERVER_ERROR;

    return ResponseEntity.status(status).body(error(status, "Internal server error"));
  }

  private ApiResponse<BaseMetaData, Void> error(HttpStatusCode status, String message) {
    return new ApiResponse<>(new BaseMetaData(status.value(), false, message));
  }
}
