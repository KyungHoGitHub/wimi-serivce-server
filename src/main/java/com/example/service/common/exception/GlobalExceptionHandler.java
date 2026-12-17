package com.example.service.common.exception;

import com.example.service.common.response.CommonResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse<Void>> handleValidation(MethodArgumentNotValidException e){
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("잘못된 요청 입니다.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(CommonResponse.fail(HttpStatus.BAD_REQUEST.value(), message));
    }
    @ExceptionHandler(AlreadyRegisteredPhoneException.class)
    public ResponseEntity<CommonResponse<Void>> handleAlreadyRegistered(AlreadyRegisteredPhoneException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT) // 409
                .body(CommonResponse.fail(HttpStatus.CONFLICT.value(), e.getMessage()));
    }

    @ExceptionHandler(NotRegisteredPhoneException.class)
    public ResponseEntity<CommonResponse<Void>> handleNotRegistered(NotRegisteredPhoneException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST) // 409
                .body(CommonResponse.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
    }

    @ExceptionHandler(FoodSpotNotFoundException.class)
    public ResponseEntity<CommonResponse<Void>> handleFoodSpotNotFound(FoodSpotNotFoundException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(CommonResponse.fail(HttpStatus.NOT_FOUND.value(), e.getMessage()));
    }

    @ExceptionHandler(PlaceNotFoundException.class)
    public ResponseEntity<CommonResponse<Void>> handlePlaceNotFound(PlaceNotFoundException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(CommonResponse.fail(HttpStatus.NOT_FOUND.value(), e.getMessage()));
    }

    @ExceptionHandler(DiaryNotFoundException.class)
    public ResponseEntity<CommonResponse<Void>> handleDiaryNotFound(DiaryNotFoundException e){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(CommonResponse.fail(HttpStatus.NOT_FOUND.value(), e.getMessage()));
    }

    // 경로/쿼리 파라미터 타입 불일치 (예: /api/travel/diaries/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<CommonResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e){
        String message = "잘못된 요청 값입니다: " + e.getName();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(CommonResponse.fail(HttpStatus.BAD_REQUEST.value(), message));
    }

    // 엔티티 도메인 검증 실패 (예: 여행 종료일이 시작일보다 빠름)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<CommonResponse<Void>> handleIllegalArgument(IllegalArgumentException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(CommonResponse.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
    }
}
