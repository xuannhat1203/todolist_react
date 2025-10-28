package com.todo.advice_controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.apache.coyote.BadRequestException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import com.todo.exception.InvalidCredentialsException;
import com.todo.exception.UserAlreadyExistsException;
import com.todo.response.DataErrorResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ResControllerAdvice {

    // ✅ Xử lý lỗi: @Valid trên @RequestBody
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return buildErrorResponse("Validation failed", errors, HttpStatus.BAD_REQUEST);
    }

    // ✅ Xử lý lỗi: @Valid trên @RequestParam, @PathVariable
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(error ->
                errors.put(error.getPropertyPath().toString(), error.getMessage())
        );
        return buildErrorResponse("Validation failed", errors, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<?> handleDisabledException(DisabledException ex, HttpServletRequest request) {
        return buildErrorResponse("Tài khoản đã bị vô hiệu hóa", null, HttpStatus.UNAUTHORIZED);
    }

    // ✅ Xử lý lỗi: dữ liệu không hợp lệ hoặc không tìm thấy
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Invalid request", errors, HttpStatus.NOT_FOUND);
    }

    // ✅ Xử lý lỗi: định dạng ngày không đúng
    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleDateTimeParseException(DateTimeParseException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Invalid date format", errors, HttpStatus.BAD_REQUEST);
    }

    // ✅ Xử lý lỗi: đường dẫn không tồn tại (Spring Boot 3+)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleNoResourceFoundException(NoResourceFoundException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Resource not found", errors, HttpStatus.NOT_FOUND);
    }


    // ✅ Xử lý lỗi: Không tìm thấy bản ghi khi dùng findById().orElseThrow()
    @ExceptionHandler(ChangeSetPersister.NotFoundException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleNotFoundException(ChangeSetPersister.NotFoundException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Not Found", errors, HttpStatus.NOT_FOUND);
    }
    // ✅ Xử lý lỗi: Không có quyền truy cập (403 Forbidden)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleAccessDeniedException(AccessDeniedException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", "Bạn không có quyền truy cập vào tài nguyên này.");
        return buildErrorResponse("Access denied", errors, HttpStatus.FORBIDDEN);
    }
    // ✅ Custom BadRequestException (nên dùng cái tự tạo, không phải của Tomcat)
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleBadRequestException(BadRequestException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Bad request", errors, HttpStatus.BAD_REQUEST);
    }

    // ✅ Custom ResourceNotFoundException
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Not found", errors, HttpStatus.NOT_FOUND);
    }
    // Lỗi: Ràng buộc dữ liệu (ví dụ: FK constraint)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", 409,
                "error", "Conflict",
                "message", "Không thể xóa vì dữ liệu đang được liên kết (ví dụ: tiến độ học viên)"
        ));
    }

    // ✅ Xử lý lỗi: User đã tồn tại
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("User already exists", errors, HttpStatus.CONFLICT);
    }

    // ✅ Xử lý lỗi: Thông tin đăng nhập không đúng
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<DataErrorResponse<Map<String, String>>> handleInvalidCredentialsException(InvalidCredentialsException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return buildErrorResponse("Invalid credentials", errors, HttpStatus.UNAUTHORIZED);
    }

    // Lỗi không xác định khác
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleServerError(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", 500,
                "error", "Internal Server Error",
                "message", ex.getMessage()
        ));
    }
    // ✅ Hàm build chung cho tất cả phản hồi lỗi (chuẩn hóa cấu trúc)
    private ResponseEntity<DataErrorResponse<Map<String, String>>> buildErrorResponse(
            String message,
            Map<String, String> errors,
            HttpStatus status
    ) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        DataErrorResponse<Map<String, String>> response = new DataErrorResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setErrors(errors);
        response.setStatus(status.name());
        response.setStatusCode(status.value());
        response.setPath(request.getRequestURI());
        response.setTimestamp(LocalDateTime.now());

        return new ResponseEntity<>(response, status);
    }
}