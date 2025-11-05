package sentia.aryamba.clinic_mgmt.core.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/**
 * HTTP error response following RFC 9457 Problem Details format.
 */
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HttpErrorRes {

    private String title;
    private String detail;
    private Integer status;
    private String errorCode;
    private String path;
    private LocalDateTime timestamp;
    private Object data;

    /**
     * Create error response from HttpException
     */
    public static HttpErrorRes from(HttpException exception, String path) {
        return HttpErrorRes.builder()
                .title(exception.getTitle())
                .detail(exception.getDetail())
                .status(exception.getStatus().value())
                .errorCode(exception.getErrorCode())
                .path(path)
                .data(exception.getData())
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response from HttpStatus and message
     */
    public static HttpErrorRes from(HttpStatus status, String title, String path) {
        return HttpErrorRes.builder()
                .title(title)
                .status(status.value())
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Create error response with all details
     */
    public static HttpErrorRes from(HttpStatus status, String title, String detail, String errorCode, String path) {
        return HttpErrorRes.builder()
                .title(title)
                .detail(detail)
                .status(status.value())
                .errorCode(errorCode)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
