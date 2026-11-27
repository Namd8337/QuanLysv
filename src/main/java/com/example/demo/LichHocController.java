package com.example.demo;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lichhoc")
public class LichHocController {
    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    private final LichHocRepository repo;

    public LichHocController(LichHocRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        return response(HttpStatus.OK, "Lấy lịch học thành công!", repo.findAll());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody LichHoc lichHoc) {
        ResponseEntity<Map<String, Object>> invalid = validate(lichHoc, null);
        if (invalid != null) {
            return invalid;
        }
        normalize(lichHoc);
        return response(HttpStatus.CREATED, "Thêm lịch học thành công!", repo.save(lichHoc));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Integer id, @RequestBody LichHoc request) {
        Optional<LichHoc> found = repo.findById(id);
        if (found.isEmpty()) {
            return response(HttpStatus.NOT_FOUND, "Không tìm thấy lịch học có mã " + id, null);
        }

        ResponseEntity<Map<String, Object>> invalid = validate(request, id);
        if (invalid != null) {
            return invalid;
        }

        LichHoc lichHoc = found.get();
        lichHoc.setTenMonHoc(request.getTenMonHoc().trim());
        lichHoc.setLop(request.getLop().trim());
        lichHoc.setThu(request.getThu());
        lichHoc.setGioBatDau(request.getGioBatDau());
        lichHoc.setGioKetThuc(request.getGioKetThuc());
        lichHoc.setGiangVien(trimToNull(request.getGiangVien()));
        lichHoc.setPhongHoc(trimToNull(request.getPhongHoc()));
        return response(HttpStatus.OK, "Cập nhật lịch học thành công!", repo.save(lichHoc));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            return response(HttpStatus.NOT_FOUND, "Không tìm thấy lịch học có mã " + id, null);
        }
        repo.deleteById(id);
        return response(HttpStatus.OK, "Xóa lịch học thành công!", null);
    }

    private ResponseEntity<Map<String, Object>> validate(LichHoc lichHoc, Integer excludedId) {
        if (lichHoc == null
                || lichHoc.getTenMonHoc() == null || lichHoc.getTenMonHoc().isBlank()
                || lichHoc.getLop() == null || lichHoc.getLop().isBlank()
                || lichHoc.getThu() == null || lichHoc.getThu() < 1 || lichHoc.getThu() > 7
                || !validTime(lichHoc.getGioBatDau()) || !validTime(lichHoc.getGioKetThuc())
                || lichHoc.getGioBatDau().compareTo(lichHoc.getGioKetThuc()) >= 0) {
            return response(HttpStatus.BAD_REQUEST,
                    "Vui lòng nhập môn học, lớp, thứ (1-7) và khoảng thời gian hợp lệ.", null);
        }

        String room = trimToNull(lichHoc.getPhongHoc());
        boolean conflict = repo.findByThu(lichHoc.getThu()).stream()
                .filter(existing -> !Objects.equals(existing.getMaLich(), excludedId))
                .filter(existing -> overlaps(lichHoc, existing))
                .anyMatch(existing ->
                        existing.getLop().equalsIgnoreCase(lichHoc.getLop().trim())
                                || (room != null && existing.getPhongHoc() != null
                                && room.equalsIgnoreCase(existing.getPhongHoc())));

        if (conflict) {
            return response(HttpStatus.CONFLICT,
                    "Lịch bị trùng giờ với lớp hoặc phòng học đã được xếp.", null);
        }
        return null;
    }

    private void normalize(LichHoc lichHoc) {
        lichHoc.setTenMonHoc(lichHoc.getTenMonHoc().trim());
        lichHoc.setLop(lichHoc.getLop().trim());
        lichHoc.setGiangVien(trimToNull(lichHoc.getGiangVien()));
        lichHoc.setPhongHoc(trimToNull(lichHoc.getPhongHoc()));
    }

    private boolean validTime(String value) {
        return value != null && TIME_PATTERN.matcher(value).matches();
    }

    private boolean overlaps(LichHoc first, LichHoc second) {
        return first.getGioBatDau().compareTo(second.getGioKetThuc()) < 0
                && first.getGioKetThuc().compareTo(second.getGioBatDau()) > 0;
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseEntity<Map<String, Object>> response(
            HttpStatus status, String message, Object data) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        if (data != null) {
            body.put("data", data);
        }
        return ResponseEntity.status(status).body(body);
    }
}
