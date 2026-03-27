package sentia.aryamba.clinic_mgmt.core.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class HttpError {
    private String errorCode;
    private String title;
    private String detail;
    private HttpStatus status;
    private Severity severity;
    private Throwable cause;
    private Object data;
    private boolean canRetry;

    public HttpError(String title, String detail) {
        this.title = title;
        this.detail = detail;
    }

    public HttpError withCause(Throwable cause) {
        this.cause = cause;
        return this;
    }

    public HttpError withErrorCode(String errorCode) {
        this.errorCode = errorCode;
        return this;
    }

    public HttpError withData(Object data) {
        this.data = data;
        return this;
    }

    //#region Custom Errors
    public static HttpError custom(HttpStatus status, String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(status);
        return error;
    }

    public static HttpError custom(HttpStatus status, String detail) {
        return custom(status, null, detail);
    }
    //#endregion


    // Bad Request
    public static HttpError badRequest(String detail) {
        return badRequest(null, detail);
    }

    public static HttpError badRequest(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.BAD_REQUEST);
        return error;
    }

    // Unauthorized
    public static HttpError unauthorized(String detail) {
        return unauthorized(null, detail);
    }

    public static HttpError unauthorized(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.UNAUTHORIZED);
        return error;
    }

    // Not Found
    public static HttpError notFound(String detail) {
        return notFound(null, detail);
    }

    public static HttpError notFound(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.NOT_FOUND);
        return error;
    }

    // Conflict
    public static HttpError conflict(String detail) {
        return conflict(null, detail);
    }

    public static HttpError conflict(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.CONFLICT);
        return error;
    }

    // Forbidden
    public static HttpError forbidden(String detail) {
        return forbidden(null, detail);
    }

    public static HttpError forbidden(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.FORBIDDEN);
        return error;
    }

    // Server Error(Internal Server Error)
    public static HttpError serverError(String detail) {
        return serverError(null, detail);
    }

    public static HttpError serverError(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return error;
    }

    // Too Many Requests (Rate Limiting)
    public static HttpError tooManyRequests(String detail) {
        return tooManyRequests(null, detail);
    }

    public static HttpError tooManyRequests(String title, String detail) {
        HttpError error = new HttpError(title, detail);
        error.setStatus(HttpStatus.TOO_MANY_REQUESTS);
        return error;
    }

    public void setErrorsAsData(Object errorMap) {
        this.data = errorMap;
    }


}
