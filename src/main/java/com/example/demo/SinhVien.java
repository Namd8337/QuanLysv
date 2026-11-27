package com.example.demo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "\"SinhVien\"")
public class SinhVien {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaSV")
    private Integer maSV;
    @Column(name = "\"HoTen\"")
    private String hoTen;

    @Column(name = "\"Email\"")
    private String email;

    @Column(name = "\"SoDienThoai\"")
    private String soDienThoai;

    @Column(name = "\"NgaySinh\"")
    private String ngaySinh;

    @Column(name = "\"GioiTinh\"")
    private String gioiTinh;

    @Column(name = "\"Lop\"")
    private String lop;

    public Integer getMaSV() { return maSV; }
    public void setMaSV(Integer maSV) { this.maSV = maSV; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(String ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getLop() { return lop; }
    public void setLop(String lop) { this.lop = lop; }
    
public String getEmail() {
    return email;
}

public void setEmail(String email) {
    this.email = email;
}

public String getSoDienThoai() {
    return soDienThoai;
}

public void setSoDienThoai(String soDienThoai) {
    this.soDienThoai = soDienThoai;
}
}