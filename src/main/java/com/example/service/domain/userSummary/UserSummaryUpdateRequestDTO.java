package com.example.service.domain.userSummary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "프로필 수정 요청 DTO (multipart/form-data)")
public class UserSummaryUpdateRequestDTO {
    @Schema(description = "닉네임", example = "경호")
    private String nickname;
    @Schema(description = "자기소개", example = "안녕하세요")
    private String description;
    @Schema(description = "프로필 이미지 파일")
    private MultipartFile profileImage;
}
