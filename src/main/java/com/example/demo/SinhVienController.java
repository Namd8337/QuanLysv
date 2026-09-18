package com.example.demo;

import java.util.List;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sinhvien")
public class SinhVienController {

    @Autowired
    private SinhVienRepository repo;

    @GetMapping
    public List<SinhVien> gtAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SinhVien> getById(@PathVariable Integer id) {
        Optional<SinhVien> sv = repo.findById(id);
        return sv.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public SinhVien create(@RequestBody SinhVien sv) {
        return repo.save(sv);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SinhVien> update(@PathVariable Integer id, @RequestBody SinhVien svMoi) {
        return repo.findById(id).map(sv -> {
            sv.setHoTen(svMoi.getHoTen());
            sv.setNgaySinh(svMoi.getNgaySinh());
            sv.setGioiTinh(svMoi.getGioiTinh());
            sv.setLop(svMoi.getLop());
            return ResponseEntity.ok(repo.save(sv));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}