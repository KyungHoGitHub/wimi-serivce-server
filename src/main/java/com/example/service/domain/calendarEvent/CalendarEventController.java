package com.example.service.domain.calendarEvent;

import com.example.service.common.response.CommonResponse;
import com.example.service.domain.calendarEvent.dto.CalendarCreateRequestDTO;
import com.example.service.domain.calendarEvent.dto.CalendarEventResponseDTO;
import com.example.service.domain.calendarEvent.dto.CalendarUpdateRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/calendar-event")
@RequiredArgsConstructor
public class CalendarEventController {

    private final CalendarEventService calendarEventService;

    @Operation(summary = "달력 이벤트 목록 조회")
    @GetMapping()
    public ResponseEntity<CommonResponse<List<CalendarEventResponseDTO>>> getCalendarEventList(
    ){
        return null;
    }

    @Operation(summary = "달력 이벤트 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse<CalendarEventResponseDTO>> getCalendarEventDetail(
            @PathVariable("id") Long calendarEventId,
            @AuthenticationPrincipal String userId
    )
    {
        return null;
    }
    @Operation(summary = "달력 이벤트 정보 수정")
    @PutMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> updateCalendarEvent(
            @PathVariable("id") Long calendarEventId,
            @AuthenticationPrincipal String userId,
            @RequestBody CalendarUpdateRequestDTO requestDTO
    ){
        return null;
    }

    @Operation(summary = "달력 이벤트 생성")
    @PostMapping()
    public ResponseEntity<CommonResponse<Void>> createCalendarEvent(
            @AuthenticationPrincipal String userId,
            @RequestBody CalendarCreateRequestDTO requestDTO
            ){
        return null;
    }

    @Operation(summary = "달력 이벤트 삭제")
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse<Void>> deleteCalendarEvent(
        @PathVariable("id") Long calendarEventId,
        @AuthenticationPrincipal String userId
    ){
        return null;
    }


}
