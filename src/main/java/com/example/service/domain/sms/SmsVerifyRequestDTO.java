package com.example.service.domain.sms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "sms 인증코드 검증 요청 DTO")
public class SmsVerifyRequestDTO {
    @Schema(description = "휴대폰 번호", example = "01012341234")
    private String phoneNumber;
    @Schema(description = "6자리 인증코드", example = "123456")
    private String code;
}
