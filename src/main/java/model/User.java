package model;

import java.util.Date;

/**
 * Thực thể User — đồng bộ với bảng tblUser trong Toàn hệ thống Nhóm 11.
 * Tham chiếu Chương 8 (Mục 8.2.7): Định danh phổ quát ID : int.
 */
public class User {
    private int ID;
    private String username;
    private String password;
    private String fullName;
    private Date dob;
    private String phone;
    private String email;
    private String role;
    private int clinicID;

    public User() {
    }

    public User(int ID, String username, String password, String fullName,
                Date dob, String phone, String email, String role, int clinicID) {
        this.ID = ID;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.dob = dob;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.clinicID = clinicID;
    }

    public int getID() {
        return ID;
    }

    public void setID(int id) {
        this.ID = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getClinicID() {
        return clinicID;
    }

    public void setClinicID(int clinicID) {
        this.clinicID = clinicID;
    }
}
