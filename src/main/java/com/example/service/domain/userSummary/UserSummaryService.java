package com.example.service.domain.userSummary;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserSummaryService {
    UserSummary getUserSummary(String phoneNumber);
    UserSummary updateUserProfile(UserSummaryUpdateRequestDTO imageUrl, String userId);
    boolean existsByPhoneNumber(String phoneNumber);
    void updatePushToken(String userId, String pushToken);
    List<String> findUserPushTokens(List<String> userIds);
    UserSummary getUserSummaryByUserId(String userId);
}
