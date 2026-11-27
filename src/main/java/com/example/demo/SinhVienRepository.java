
package com.example.demo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SinhVienRepository
        extends JpaRepository<SinhVien, Integer> {

    List<SinhVien> findByHoTenContainingIgnoreCase(String hoTen);
    // Kiểm tra email đã tồn tại
    boolean existsByEmail(String email);

    // Kiểm tra số điện thoại đã tồn tại
    boolean existsBySoDienThoai(String soDienThoai);

    // Kiểm tra email thuộc sinh viên khác khi sửa
    boolean existsByEmailAndMaSVNot(String email, Integer maSV);

    // Kiểm tra số điện thoại thuộc sinh viên khác khi sửa
    boolean existsBySoDienThoaiAndMaSVNot(
            String soDienThoai, Integer maSV);
}
