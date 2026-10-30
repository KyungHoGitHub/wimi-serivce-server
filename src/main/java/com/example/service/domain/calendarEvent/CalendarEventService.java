package com.example.service.domain.calendarEvent;

import com.example.service.domain.calendarEvent.dto.CalendarEventResponseDTO;

import java.util.List;

public interface CalendarEventService {
    void createCalendarEvent();
    void updateCalendarEvent();
    void deleteCalendarEvent();
    List<CalendarEventResponseDTO>getCalendarEventList();
    CalendarEventResponseDTO getCalendarEventDetail();
}
