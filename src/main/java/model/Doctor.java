package model;

import java.util.Date;

/**
 * Thực thể Doctor kế thừa từ User.
 * Ánh xạ sang bảng Doctor (tblUserID PK/FK, specialty) theo Cách 3 (1 bảng/1 lớp).
 */
public class Doctor extends User {
    private String specialty;

    public Doctor() {
        super();
    }

    public Doctor(int ID, String username, String password, String fullName,
                  Date dob, String phone, String email, String role,
                  int clinicID, String specialty) {
        super(ID, username, password, fullName, dob, phone, email, role, clinicID);
        this.specialty = specialty;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }
}
