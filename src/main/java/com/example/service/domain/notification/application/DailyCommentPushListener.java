package com.example.service.domain.notification.application;

import com.example.service.domain.daily.DailyService;
import com.example.service.domain.daily.domain.evnet.DailyCommentCreatedEvent;
import com.example.service.domain.dailyComment.DailyCommentRepository;
import com.example.service.domain.expo.ExpoService;
import com.example.service.domain.groupMember.GroupMemberResponse;
import com.example.service.domain.groupMember.GroupMemberService;
import com.example.service.domain.notification.NotificationType;
import com.example.service.domain.userSummary.UserSummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyCommentPushListener {

    private final GroupMemberService groupMemberService;
    private final UserSummaryService userSummaryService;
    private final ExpoService expoService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(DailyCommentCreatedEvent event) {
        try {
            List<String> receiverIds = groupMemberService.getGroupMemberList(event.groupId()).stream()
                    .map(GroupMemberResponse::getUserId)
                    .filter(id -> !id.equals(event.userId()))
                    .toList();
            if (receiverIds.isEmpty())
                return;

            List<String> tokens = userSummaryService.findUserPushTokens(receiverIds);
            if (tokens.isEmpty())
                return;

            String nickname = userSummaryService
                    .getUserSummaryByUserId(event.userId())
                    .getNickname();

            expoService.sendPushBatch(
                    tokens,
                    "새 댓글",
                    nickname + "님이 댓글을 남겼어요",
                    Map.of("type", NotificationType.DAILY_COMMENT_CREATED.name(),
                            "dailyId", event.dailyId(),
                            "commentId", event.commentId()));
        } catch (Exception e) {
            log.error("일상 댓글 푸시 발송 실패 - commentId: {}", event.commentId(), e);
        }
    }
}