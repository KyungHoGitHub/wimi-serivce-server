package com.example.service.domain.calendarEvent;

import com.example.service.common.response.CommonResponse;
import com.example.service.domain.calendarEvent.dto.CalendarCreateRequestDTO;
import com.example.service.domain.calendarEvent.dto.CalendarEventResponseDTO;
import com.example.service.domain.calendarEvent.dto.CalendarUpdateRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "CalendarEvent", description = "달력 이벤트 API")
@RestController
@RequestMapping("/calendar-event")
@RequiredArgsConstructor
public class CalendarEventController {

    private final CalendarEventService calendarEventService;

    @Operation(summary = "달력 이벤트 목록 조회", description = "달력 이벤트 목록을 반환한다. (미구현: 현재 빈 응답 반환)")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping()
    public ResponseEntity<CommonResponse<List<CalendarEventResponseDTO>>> getCalendarEventList(
    ){
        return null;
    }

    @Operation(summary = "달력 이벤트 상세 조회", description = "달력 이벤트 ID로 상세 정보를 반환한다. (미구현: 현재 빈 응답 반환)")
    @ApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse<CalendarEventResponseDTO>> getCalendarEventDetail(
            @Parameter(description = "달력 이벤트 ID", example = "1") @PathVariable("id") Long calendarEventId,
            @AuthenticationPrincipal String userId
    )
    {
        return null;
    }
    @Operation(summary = "달력 이벤트 수정", description = "달력 이벤트 정보를 수정한다. (미구현: 현재 빈 응답 반환)")
    @ApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> updateCalendarEvent(
            @Parameter(description = "달력 이벤트 ID", example = "1") @PathVariable("id") Long calendarEventId,
            @AuthenticationPrincipal String userId,
            @RequestBody CalendarUpdateRequestDTO requestDTO
    ){
        return null;
    }

    @Operation(summary = "달력 이벤트 생성", description = "새로운 달력 이벤트를 생성한다. (미구현: 현재 빈 응답 반환)")
    @ApiResponse(responseCode = "200", description = "생성 성공")
    @PostMapping()
    public ResponseEntity<CommonResponse<Void>> createCalendarEvent(
            @AuthenticationPrincipal String userId,
            @RequestBody CalendarCreateRequestDTO requestDTO
            ){
        return null;
    }

    @Operation(summary = "달력 이벤트 삭제", description = "달력 이벤트를 삭제한다. (미구현: 현재 빈 응답 반환)")
    @ApiResponse(responseCode = "200", description = "삭제 성공")
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> deleteCalendarEvent(
        @Parameter(description = "달력 이벤트 ID", example = "1") @PathVariable("id") Long calendarEventId,
        @AuthenticationPrincipal String userId
    ){
        return null;
    }


}
