package com.example.service.domain.image;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Image", description = "이미지 업로드 API")
@RestController
public class UploadController {

    @Value("${server.url}")
    private String serverUrl;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Operation(summary = "그룹 이미지 업로드", description = "이미지 파일을 서버에 저장하고 접근 URL을 imageUrl 필드로 반환한다.")
    @ApiResponse(responseCode = "200", description = "업로드 성공")
    @SecurityRequirements()
    @PostMapping("/api/group/image")
    public ResponseEntity<Map<String,String>> uploadImage(@Parameter(description = "업로드할 이미지 파일") @RequestParam("file")MultipartFile file)throws IOException{

      String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path savePath = Paths.get(uploadDir, fileName);

        Files.createDirectories(savePath.getParent());
        file.transferTo(savePath.toFile());

        String imageUrl = serverUrl + "/images/" + fileName;
        return ResponseEntity.ok(Map.of("imageUrl",imageUrl));
    }
}
