package model;

import java.util.Date;

/**
 * Thực thể Client (Khách hàng/Bệnh nhân) — ánh xạ sang bảng tblClient dùng chung toàn hệ thống.
 */
public class Client {
    private int ID;
    private String fullName;
    private Date dob;
    private String gender;
    private String phone;
    private String address;
    private String CIN;

    public Client() {
    }

    public Client(int ID, String fullName, Date dob, String gender,
                  String phone, String address, String CIN) {
        this.ID = ID;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.CIN = CIN;
    }

    public int getID() {
        return ID;
    }

    public void setID(int id) {
        this.ID = id;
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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCIN() {
        return CIN;
    }

    public void setCIN(String cin) {
        this.CIN = cin;
    }
}
