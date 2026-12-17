package com.example.service.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SuccessCode {


    DAILY_CREATED(HttpStatus.CREATED,"일상이 성공적으로 생성되었습니다."),
    SMS_SEND(HttpStatus.OK , "sms 인증코드 발송이 성공적으로 처리 되었습니다."),
    SMS_VARIFY(HttpStatus.OK, "sms 인증코드 검증 성공"),
    DIARY_CREATED(HttpStatus.CREATED, "여행 다이어리가 등록되었습니다."),
    DIARY_UPDATED(HttpStatus.OK, "여행 다이어리가 수정되었습니다."),
    DIARY_DELETED(HttpStatus.OK, "여행 다이어리가 삭제되었습니다.");

    private final HttpStatus status;
    private final String message;
}
