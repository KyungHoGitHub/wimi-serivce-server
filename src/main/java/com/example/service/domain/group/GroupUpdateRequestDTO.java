package com.example.service.domain.group;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Schema(description = "그룹 수정 요청 DTO (multipart/form-data)")
public class GroupUpdateRequestDTO {

        @Schema(description = "그룹 이름", example = "우리 가족")
        private String name;
        @Schema(description = "그룹 소개", example = "가족 일상 공유 그룹")
        private String content;

        @Schema(description = "그룹 대표 이미지 파일")
        private MultipartFile image;

}
