package sentia.aryamba.clinic_mgmt.core.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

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
    private String exceptionMessage;
    private Object stackTrace;

    public static HttpErrorRes from(HttpException exception, String path) {
        return HttpErrorRes.builder()
                .title(exception.getTitle())
                .detail(exception.getDetail())
                .status(exception.getStatus().value())
                .errorCode(exception.getErrorCode())
                .path(path)
                .data(exception.getData())
                .exceptionMessage(exception.getMessage())
                .stackTrace(convertStackTraceToString(exception))
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static HttpErrorRes from(HttpStatus status, String title, String path) {
        return HttpErrorRes.builder()
                .title(title)
                .status(status.value())
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }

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

    public static HttpErrorRes from(HttpStatus status, String title, String detail, String errorCode, String path, Exception exception) {
        return HttpErrorRes.builder()
                .title(title)
                .detail(detail)
                .status(status.value())
                .errorCode(errorCode)
                .path(path)
                .exceptionMessage(exception.getMessage())
                .stackTrace(convertStackTraceToString(exception))
                .timestamp(LocalDateTime.now())
                .build();
    }

    private static String convertStackTraceToString(Exception exception) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        return sw.toString();
    }
}
