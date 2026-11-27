package com.example.demo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LichHocRepository extends JpaRepository<LichHoc, Integer> {
    List<LichHoc> findByThu(Integer thu);
}
