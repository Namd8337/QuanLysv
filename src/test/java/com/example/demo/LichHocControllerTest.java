package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class LichHocControllerTest {
    @Mock
    private LichHocRepository repo;

    @InjectMocks
    private LichHocController controller;

    @Test
    void rejectsInvalidTimeRange() {
        LichHoc request = lesson("Cơ sở dữ liệu", "CNTT K24A", 1, "10:00", "09:00", "B203");

        ResponseEntity<Map<String, Object>> response = controller.create(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void rejectsMissingScheduleBody() {
        ResponseEntity<Map<String, Object>> response = controller.create(null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void rejectsOverlappingClassSchedule() {
        LichHoc existing = lesson("Lập trình Java", "CNTT K24A", 1, "08:00", "09:30", "B203");
        existing.setMaLich(10);
        when(repo.findByThu(1)).thenReturn(List.of(existing));
        LichHoc request = lesson("Cơ sở dữ liệu", "CNTT K24A", 1, "09:00", "10:00", "B204");

        ResponseEntity<Map<String, Object>> response = controller.create(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void rejectsRoomConflictAcrossDifferentClasses() {
        LichHoc existing = lesson("Lập trình Java", "CNTT K24A", 1, "08:00", "09:30", "B203");
        existing.setMaLich(10);
        when(repo.findByThu(1)).thenReturn(List.of(existing));
        LichHoc request = lesson("Cơ sở dữ liệu", "CNTT K24B", 1, "09:00", "10:00", "b203");

        ResponseEntity<Map<String, Object>> response = controller.create(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void savesNonOverlappingLesson() {
        when(repo.findByThu(1)).thenReturn(List.of());
        when(repo.save(any(LichHoc.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LichHoc request = lesson("Cơ sở dữ liệu", "CNTT K24A", 1, "09:00", "10:00", "B203");

        ResponseEntity<Map<String, Object>> response = controller.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Cơ sở dữ liệu", ((LichHoc) response.getBody().get("data")).getTenMonHoc());
        verify(repo).save(request);
    }

    private LichHoc lesson(
            String subject, String className, int day, String start, String end, String room) {
        LichHoc lesson = new LichHoc();
        lesson.setTenMonHoc(subject);
        lesson.setLop(className);
        lesson.setThu(day);
        lesson.setGioBatDau(start);
        lesson.setGioKetThuc(end);
        lesson.setPhongHoc(room);
        return lesson;
    }
}
