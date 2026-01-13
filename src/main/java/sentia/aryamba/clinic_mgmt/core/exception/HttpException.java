package sentia.aryamba.clinic_mgmt.core.exception;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

/**
 * HTTP exception with status code for REST API responses.
 * Extends AppException to include HTTP status information.
 */
@Getter
@Setter
public class HttpException extends AppException {

    private HttpStatus status;

    public HttpException(HttpStatus status, String title) {
        super(title);
        this.status = status;
    }

    public HttpException(HttpStatus status, String title, String detail) {
        super(null, title, detail);
        this.status = status;
    }

    public static HttpException requestBodyRequired() {
        return new HttpException(HttpStatus.BAD_REQUEST, "Request body is required");
    }

    public static HttpException badRequest(String title) {
        return new HttpException(HttpStatus.BAD_REQUEST, title);
    }

    public static HttpException badRequest(String title, String detail) {
        return new HttpException(HttpStatus.BAD_REQUEST, title, detail);
    }

    public static HttpException unauthorized(String title) {
        return new HttpException(HttpStatus.UNAUTHORIZED, title);
    }

    public static HttpException unauthorized() {
        return new HttpException(HttpStatus.UNAUTHORIZED, "Unauthorized");
    }

    public static HttpException unauthorized(String title, String detail) {
        return new HttpException(HttpStatus.UNAUTHORIZED, title, detail);
    }

    public static HttpException forbidden() {
        return new HttpException(HttpStatus.FORBIDDEN, "Forbidden");
    }

    public static HttpException forbidden(String title) {
        return new HttpException(HttpStatus.FORBIDDEN, title);
    }

    public static HttpException forbidden(String title, String detail) {
        return new HttpException(HttpStatus.FORBIDDEN, title, detail);
    }

    public static HttpException notFound(String title) {
        return new HttpException(HttpStatus.NOT_FOUND, title);
    }

    public static HttpException notFound(String title, String detail) {
        return new HttpException(HttpStatus.NOT_FOUND, title, detail);
    }

    public static HttpException notFound() {
        return new HttpException(HttpStatus.NOT_FOUND, "Not Found");
    }

    public static HttpException serverError(String title) {
        return new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, title);
    }

    public static HttpException serverError(String title, String detail) {
        return new HttpException(HttpStatus.INTERNAL_SERVER_ERROR, title, detail);
    }

    public static HttpException fromError(String defaultTitle, HttpError error) {
        String resolvedTitle = error.getTitle() != null ? error.getTitle() : defaultTitle;
        HttpException httpException = fromError(error);
        httpException.setTitle(resolvedTitle);
        return httpException;
    }

    public static HttpException fromError(HttpError error) {
        HttpException httpException = new HttpException(error.getStatus(), error.getTitle(), error.getDetail());
        httpException.setErrorCode(error.getErrorCode());
        httpException.setSeverity(error.getSeverity());
        httpException.initCause(error.getCause());
        httpException.setData(error.getData());
        return httpException;
    }
}