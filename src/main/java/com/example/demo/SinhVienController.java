
package com.example.demo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sinhvien")
public class SinhVienController {

    @Autowired
    private SinhVienRepository repo;

    // 1. Lấy tất cả sinh viên
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        List<SinhVien> danhSach = repo.findAll();

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Lấy danh sách sinh viên thành công!");
        result.put("data", danhSach);

        
        return ResponseEntity.ok(result);
    }

    // 2. Lấy sinh viên theo ID
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable Integer id) {

        Optional<SinhVien> optional = repo.findById(id);
        Map<String, Object> result = new HashMap<>();

        if (optional.isPresent()) {
            result.put("message", "Lấy thông tin sinh viên thành công!");
            result.put("data", optional.get());
            return ResponseEntity.ok(result);
        } else {
            result.put("message", "Không tìm thấy sinh viên có mã " + id);
            return ResponseEntity.status(404).body(result);
        }
    }

    // 3. Thêm sinh viên
    @PostMapping
public ResponseEntity<Map<String, Object>> create(
        @RequestBody SinhVien sv) {

    Map<String, Object> result = new HashMap<>();

    // Kiểm tra email trùng
    if (sv.getEmail() != null
            && !sv.getEmail().isBlank()
            && repo.existsByEmail(sv.getEmail())) {

        result.put("message", "Email đã tồn tại!");
        return ResponseEntity.status(409).body(result);
    }

    // Kiểm tra số điện thoại trùng
    if (sv.getSoDienThoai() != null
            && !sv.getSoDienThoai().isBlank()
            && repo.existsBySoDienThoai(sv.getSoDienThoai())) {

        result.put("message", "Số điện thoại đã tồn tại!");
        return ResponseEntity.status(409).body(result);
    }

    // Nếu không trùng thì thêm sinh viên
    SinhVien saved = repo.save(sv);

    result.put("message", "Thêm sinh viên thành công!");
    result.put("data", saved);

    return ResponseEntity.ok(result);
}

    // 4. Sửa sinh viên theo ID
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Integer id,
            @RequestBody SinhVien svMoi) {

        Optional<SinhVien> optional = repo.findById(id);
        Map<String, Object> result = new HashMap<>();

        if (optional.isEmpty()) {
            result.put("message", "Không tìm thấy sinh viên có mã " + id);
            return ResponseEntity.status(404).body(result);
        }

        SinhVien sv = optional.get();

        sv.setHoTen(svMoi.getHoTen());
        sv.setEmail(svMoi.getEmail());
        sv.setSoDienThoai(svMoi.getSoDienThoai());
        sv.setNgaySinh(svMoi.getNgaySinh());
        sv.setGioiTinh(svMoi.getGioiTinh());
        sv.setLop(svMoi.getLop());

        SinhVien updated = repo.save(sv);

        result.put("message", "Sửa sinh viên thành công!");
        result.put("data", updated);

        return ResponseEntity.ok(result);
    }

    // 5. Xóa sinh viên theo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(
            @PathVariable Integer id) {

        Map<String, Object> result = new HashMap<>();

        if (!repo.existsById(id)) {
            result.put("message", "Không tìm thấy sinh viên có mã " + id);
            return ResponseEntity.status(404).body(result);
        }

        repo.deleteById(id);

        result.put("message", "Xóa sinh viên có mã " + id + " thành công!");

        return ResponseEntity.ok(result);
    }

    // 6. Tìm kiếm sinh viên theo họ tên
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(
            @RequestParam String hoTen) {

        List<SinhVien> danhSach =
                repo.findByHoTenContainingIgnoreCase(hoTen);

        Map<String, Object> result = new HashMap<>();

        if (danhSach.isEmpty()) {
            result.put("message", "Không tìm thấy sinh viên phù hợp!");
            result.put("data", danhSach);
            return ResponseEntity.ok(result);
        }

        result.put("message", "Tìm kiếm sinh viên thành công!");
        result.put("data", danhSach);

        return ResponseEntity.ok(result);
    }
}