package sentia.aryamba.clinic_mgmt.core.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.ForgetPasswordException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpException.class)
    public ResponseEntity<HttpErrorRes> handleHttpException(HttpException ex, HttpServletRequest request) {
        log.error("HttpException: {}", ex.getMessage(), ex);

        HttpErrorRes res = HttpErrorRes.from(ex, request.getRequestURI());
        return ResponseEntity.status(ex.getStatus()).body(res);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<HttpErrorRes> handleAppException(AppException ex, HttpServletRequest request) {
        log.error("AppException: {}", ex.getMessage(), ex);

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getTitle() != null ? ex.getTitle() : "Internal Server Error",
                ex.getDetail(),
                ex.getErrorCode(),
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<HttpErrorRes> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        log.warn("Validation error: {}", ex.getMessage());

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();

        String detail = String.join("; ", errors);

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                detail,
                "VALIDATION_ERROR",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<HttpErrorRes> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        log.warn("Method not supported: {}", ex.getMessage());

        String supportedMethods = ex.getSupportedHttpMethods() != null
                ? ex.getSupportedHttpMethods().toString()
                : "N/A";

        String detail = "Request method '" + ex.getMethod() + "' not supported. Supported methods: " + supportedMethods;

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Method Not Allowed",
                detail,
                "METHOD_NOT_ALLOWED",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(res);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<HttpErrorRes> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {
        log.warn("Media type not supported: {}", ex.getMessage());

        String detail = "Media type '" + ex.getContentType() + "' not supported. Supported media types: " +
                ex.getSupportedMediaTypes();

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported Media Type",
                detail,
                "UNSUPPORTED_MEDIA_TYPE",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(res);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<HttpErrorRes> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request
    ) {
        log.warn("Missing request parameter: {}", ex.getMessage());

        String detail = "Required request parameter '" + ex.getParameterName() + "' is missing";

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.BAD_REQUEST,
                "Missing Required Parameter",
                detail,
                "MISSING_PARAMETER",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<HttpErrorRes> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        log.warn("Type mismatch: {}", ex.getMessage());

        assert ex.getRequiredType() != null;
        String detail = "Parameter '" + ex.getName() + "' has an invalid value '" + ex.getValue() +
                "'. Expected type: " + ex.getRequiredType().getSimpleName();

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.BAD_REQUEST,
                "Invalid Parameter Type",
                detail,
                "TYPE_MISMATCH",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<HttpErrorRes> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        log.warn("Malformed JSON: {}", ex.getMessage());

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.BAD_REQUEST,
                "Malformed JSON Request",
                "The request body could not be parsed. Please check your JSON format.",
                "MALFORMED_JSON",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<HttpErrorRes> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        log.warn("Resource not found: {}", ex.getMessage());

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.NOT_FOUND,
                "Resource Not Found",
                "The requested resource does not exist.",
                "RESOURCE_NOT_FOUND",
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<HttpErrorRes> handleAllExceptions(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);

        HttpErrorRes res = HttpErrorRes.from(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "An unexpected error occurred. Please try again later.",
                null,
                request.getRequestURI(),
                ex
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<String> handleMaxSize(MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body("File size exceeds allowed limit");
    }

    @ExceptionHandler(ForgetPasswordException.class)
    public ResponseEntity<Map<String, String>> handleForgetPasswordException(ForgetPasswordException ex) {

        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", ex.getError());
        errorResponse.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
