package com.example.service.domain.notification.application;


import com.example.service.domain.daily.domain.evnet.DailyCreatedEvent;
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

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DailyPushListener {

    private final GroupMemberService groupMemberService;
    private final UserSummaryService userSummaryService;
    private final ExpoService expoService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(DailyCreatedEvent event){
        try{
            List<String>  receiverIds = groupMemberService.getGroupMemberList(event.groupId()).stream()
                    .map(GroupMemberResponse::getUserId)
                    .filter(id -> !id.equals(event.authorId()))
                    .toList();
            if(receiverIds.isEmpty())
                return;

            List<String> tokens = userSummaryService.findUserPushTokens(receiverIds);
            if(tokens.isEmpty())
                return;

            String nickname = userSummaryService
                    .getUserSummaryByUserId(event.authorId())
                    .getNickname();

            expoService.sendPushBatch(
                    tokens,
                    nickname + "님의 새로운 앨범의 새 글이",
                    "올라왔어요",
                    Map.of("type", NotificationType.DAILY_CREATED.name(),
                            "dailyId", event.dailyId()));
        }catch(Exception e){
            log.error("일상글 푸시 발송 실패");
        }
    }

}
