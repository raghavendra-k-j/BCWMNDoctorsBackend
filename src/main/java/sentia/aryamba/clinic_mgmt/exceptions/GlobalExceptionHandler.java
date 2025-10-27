package sentia.aryamba.clinic_mgmt.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions.AppException;
import sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions.TokenException;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.exception.DoctorAvailabilityException;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.exception.DoctorAvailabilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.exception.FacilityBranchAlreadyExistsException;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.exception.FacilityBranchInactiveException;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.exception.FacilityBranchNotFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(),
                                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                "Internal Server Error",
                                                ex.getMessage(),
                                                request.getDescription(false));
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppExceptions(Exception ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(),
                                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                "Internal Server Error",
                                                ex.getMessage(),
                                                request.getDescription(false));
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(TokenException.class)
    public ResponseEntity<ErrorResponse> handleTokenException(Exception ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(),
                                                HttpStatus.UNAUTHORIZED.value(),
                                                "Token is Expired or InValid",
                                                ex.getMessage(),
                                                request.getDescription(false));
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(FacilityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFacilityNotFound(FacilityNotFoundException ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(),
                                                HttpStatus.NOT_FOUND.value(),
                                                "Facility Not Found",
                                                ex.getMessage(),
                                                request.getDescription(false),
                                                "FACILITY_NOT_FOUND");
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationError(DataIntegrityViolationException ex, WebRequest request) {
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(),
                                                HttpStatus.BAD_REQUEST.value(),
                                                ex.getMostSpecificCause().getMessage(),
                                                ex.getLocalizedMessage(),
                                                request.getDescription(false));
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream().map(error -> error.getField() + ": " + error.getDefaultMessage()).toList();
        StringBuilder errorMessage = new StringBuilder();
        errors.forEach(errorMessage::append);
        ErrorResponse error = new ErrorResponse(LocalDateTime.now(),
                                                HttpStatus.BAD_REQUEST.value(),
                                                errorMessage.toString(),
                                                ex.getLocalizedMessage(),
                                                request.getDescription(false));
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(FacilityBranchNotFoundException.class)
    public ResponseEntity<String> handleNotFound(FacilityBranchNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(FacilityBranchAlreadyExistsException.class)
    public ResponseEntity<String> handleAlreadyExists(FacilityBranchAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(FacilityBranchInactiveException.class)
    public ResponseEntity<String> handleInactive(FacilityBranchInactiveException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(DoctorAvailabilityNotFoundException.class)
    public ResponseEntity<String> handleDoctorAvailabilityNotFound(DoctorAvailabilityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(DoctorAvailabilityException.class)
    public ResponseEntity<Object> handleDoctorAvailabilityException(DoctorAvailabilityException ex) {
        log.error("Doctor Availability Exception: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getErrorCode(), ex.getMessage());
    }

    private ResponseEntity<Object> buildErrorResponse(HttpStatus status, String errorCode, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("errorCode", errorCode);
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
