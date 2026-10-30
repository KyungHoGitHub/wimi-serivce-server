package com.example.service.domain.dailyApplicaion;

import com.example.service.domain.daily.Daily;
import com.example.service.domain.daily.domain.evnet.DailyCreatedEvent;
import com.example.service.domain.daily.dto.DailyCreateRequestDTO;
import com.example.service.domain.daily.DailyRepository;
import com.example.service.domain.daily.DailyService;
import com.example.service.domain.daily.dto.DailyCreateResponse;
import com.example.service.domain.dailyImage.DailyImageService;
import com.example.service.domain.expo.ExpoService;
import com.example.service.domain.groupMember.GroupMemberResponse;
import com.example.service.domain.groupMember.GroupMemberService;
import com.example.service.domain.log.ActivityLog;
import com.example.service.domain.log.ActivityLogService;
import com.example.service.domain.log.LogAction;
import com.example.service.domain.userSummary.UserSummary;
import com.example.service.domain.userSummary.UserSummaryRepository;
import com.example.service.domain.userSummary.UserSummaryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;      // ✅ Spring Data
import org.springframework.data.domain.Pageable;  // ✅ Spring Data

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DailyApplicationServiceImpl implements DailyApplicationService {

    private final DailyService dailyService;
    private final DailyImageService dailyImageService;
    private final DailyRepository dailyRepository;
    private final ActivityLogService activityLogService;
    private final ObjectMapper objectMapper;
    private final UserSummaryService userSummaryService;
    private final GroupMemberService groupMemberService;
    private final ExpoService expoService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public DailyCreateResponse createDaily(DailyCreateRequestDTO requestDTO, String userId) {

        log.info("일상 생성 시작 - userId: {}, groupId: {}", userId, requestDTO.getGroupId());

        try {
            Daily daily = dailyService.createDaily(requestDTO, userId);
            log.debug("일상 저장 완료 - dailyId: {}", daily.getId());

            // 사용자가 이미지를 올린 경우
            if (requestDTO.getImages() != null) {
                log.debug("일상 이미지 업로드 시작 - dailyId: {}", daily.getId());
                dailyImageService.createDailyImage(daily.getId(), requestDTO.getImages());
                log.debug("일상 이미지 업로드 완료 - dailyId: {}", daily.getId());
            }

            activityLogService.saveActivityLog(ActivityLog.builder()
                    .userId(userId)
                    .action(LogAction.DAILY_CREATE.name())
                    .targetId(daily.getId())
                    .status("SUCCESS")
                    .build());

            log.info("일상 생성 완료 - dailyId: {}", daily.getId());

//            List<GroupMemberResponse> groupMemberList  = groupMemberService.getGroupMemberList(daily.getGroupId());
//            List<String> userIds = groupMemberList.stream().map(GroupMemberResponse::getUserId).toList();
//            List<String> filtered = userIds.stream().filter(id -> !id.equals(userId)).toList();
//            UserSummary userSummary = userSummaryService.getUserSummaryByUserId(userId);
//            expoService.sendPUshBatch(userSummaryService.findUserPushTokens(userIds),daily.getId(),userSummary.getNickname());

            eventPublisher.publishEvent(new DailyCreatedEvent(daily.getId(), daily.getGroupId(),userId));

            return DailyCreateResponse.from(daily);

        } catch (Exception e) {
            activityLogService.saveActivityLog(ActivityLog.builder()
                    .userId(userId)
                    .action(LogAction.DAILY_CREATE.name())
                    .status("FAIL")
                    .errorMsg(e.getMessage())
                    .build());
            log.error("일상 생성 실패 - userId: {}", userId, e);
            throw e;
        }
    }

    @Override
    public Page<DailyResponseDTO> getDailyList(String userId,Long groupId, Pageable pageable) {
        return dailyRepository.findDailyListByUserId(userId, groupId,pageable)
                .map(p -> DailyResponseDTO.builder()
                        .id(p.getId())
                        .title(p.getTitle())
                        .content(p.getContent())
                        .thumbnailUrl(p.getThumbnailUrl())
                        .createdAt(p.getCreatedAt())
                        .commentCount(p.getCommentCount())
                        .likeCount(p.getLikeCount())
                        .authorNickname(p.getAuthorNickname())
                        .authorImageUrl(p.getAuthorImageUrl())
                        .build());
    }

    @Override
    public DailyResponseDTO getDailyDetail(Long dailyId, String userId) {
        return dailyRepository.findDailyById(dailyId)
                .map(p -> DailyResponseDTO.builder()
                        .id(p.getId())
                        .title(p.getTitle())
                        .name(p.getName())
                        .content(p.getContent())
                        .images(parseImages(p.getImages()))
                        .createdAt(p.getCreatedAt())
                        .isOwner(userId.equals(p.getCreatedUserId()))
                        .build())
                .orElseThrow(() -> new RuntimeException("일상을 찾을 수 없습니다."));
    }

    @Override
    public List<DailyMyListResponseDTO> getDailyMyList(String userId) {
        return dailyRepository.findDailyMyList(userId)
                .stream()
                .map(p -> DailyMyListResponseDTO.builder()
                        .dailyId(p.getDailyId())
                        .imageUrl(p.getImageUrl())
                        .imageCount(p.getImageCount())
                        .createdAt(p.getCreatedAt())
                        .build())
                .toList();
    }

    private List<DailyResponseDTO.ImageDTO> parseImages(String json) {
        if (json == null) return List.of();
        try {
            return objectMapper.readValue(
                    json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, DailyResponseDTO.ImageDTO.class)
            );
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
