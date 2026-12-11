package com.example.service.domain.userSummary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "푸시 토큰 저장 요청 DTO")
public class UserSummaryPushTokenRequestDTO {
    @Schema(description = "Expo 푸시 토큰", example = "ExponentPushToken[xxxxxxxxxxxxxxxxxxxxxx]")
    private String pushToken;
}
