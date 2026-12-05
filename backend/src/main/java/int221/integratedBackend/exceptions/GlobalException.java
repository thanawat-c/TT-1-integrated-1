package int221.integratedBackend.exceptions;

import int221.integratedBackend.dtos.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalException {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, String path) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setTimestamp(formatter.format(ZonedDateTime.now()));
        errorResponse.setError(status.getReasonPhrase());
        errorResponse.setStatus(status.value());
        errorResponse.setMessage(message);
        errorResponse.setPath(path);
        return ResponseEntity.status(status).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFoundException(NotFoundException notFoundException , HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, notFoundException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(CreateFailedException.class)
    public ResponseEntity<ErrorResponse> handleCreateFailedException(CreateFailedException createFailedException , HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, createFailedException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ParameterMissingException.class)
    public ResponseEntity<ErrorResponse> handlePageParameterMissingException(ParameterMissingException pageParameterMissingException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, pageParameterMissingException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException illegalStateException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, illegalStateException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(EmailVerificationException.class)
    public ResponseEntity<ErrorResponse> handleEmailVerificationException(EmailVerificationException emailVerificationException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, emailVerificationException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse> handleConflictException(ConflictException conflictException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, conflictException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MissingRequestBodyException.class)
    public ResponseEntity<ErrorResponse> handleMissingRequestBodyException(MissingRequestBodyException missingRequestBodyException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, missingRequestBodyException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(UnauthorizedException unauthorizedException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, unauthorizedException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException badRequestException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, badRequestException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbiddenException(ForbiddenException forbiddenException, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.FORBIDDEN, forbiddenException.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ErrorResponse> handleTooManyRequestsException(TooManyRequestsException exception, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.TOO_MANY_REQUESTS, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors, request.getRequestURI());
    }
}
