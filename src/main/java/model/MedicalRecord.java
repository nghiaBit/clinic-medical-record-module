package model;

import java.util.Date;

/**
 * Thực thể MedicalRecord — ánh xạ sang bảng tblMedicalRecord.
 * Tuân thủ bất biến OCL (Chương 10 - Mục 10.6.1):
 *   inv validReferences: self.clientID > 0 and self.doctorID > 0
 *   inv requiredClinicalFields: self.symptoms.size() > 0 and self.diagnosis.size() > 0
 *   inv validLifecycleStatus: Set{'Active', 'Inactive', 'Archived'}->includes(self.status)
 */
public class MedicalRecord {
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE = "Inactive";
    public static final String STATUS_ARCHIVED = "Archived";

    private int ID;
    private int clientID;
    private int doctorID;
    private Date checkUpDate;
    private String symptoms;
    private String diagnosis;
    private String prescription;
    private String conclusion;
    private String note;
    private String status;

    private Client client;
    private Doctor doctor;

    public MedicalRecord() {
        this.status = STATUS_ACTIVE;
    }

    public MedicalRecord(int clientID, int doctorID, String symptoms, String diagnosis,
                         String prescription, String conclusion, String note) {
        this.clientID = clientID;
        this.doctorID = doctorID;
        this.checkUpDate = new Date();
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.prescription = prescription;
        this.conclusion = conclusion;
        this.note = note;
        this.status = STATUS_ACTIVE;
    }

    /**
     * Cập nhật các trường chuyên môn theo biểu đồ tuần tự thiết kế UpdateMedicalRecord.
     */
    public void updateAttributes(MedicalRecord updatedData) {
        this.symptoms = updatedData.getSymptoms();
        this.diagnosis = updatedData.getDiagnosis();
        this.prescription = updatedData.getPrescription();
        this.conclusion = updatedData.getConclusion();
        this.note = updatedData.getNote();
    }

    /**
     * Kiểm tra 3 bất biến OCL của lớp MedicalRecord.
     */
    public boolean checkInvariants() {
        boolean validReferences = this.clientID > 0 && this.doctorID > 0;
        boolean requiredClinicalFields = this.symptoms != null && !this.symptoms.trim().isEmpty()
                && this.diagnosis != null && !this.diagnosis.trim().isEmpty();
        boolean validLifecycleStatus = STATUS_ACTIVE.equals(this.status)
                || STATUS_INACTIVE.equals(this.status)
                || STATUS_ARCHIVED.equals(this.status);
        return validReferences && requiredClinicalFields && validLifecycleStatus;
    }

    public String getFormattedCode() {
        return String.format("MR%04d", this.ID);
    }

    public int getID() {
        return ID;
    }

    public void setID(int id) {
        this.ID = id;
    }

    public int getClientID() {
        return clientID;
    }

    public void setClientID(int clientID) {
        this.clientID = clientID;
    }

    public int getDoctorID() {
        return doctorID;
    }

    public void setDoctorID(int doctorID) {
        this.doctorID = doctorID;
    }

    public Date getCheckUpDate() {
        return checkUpDate;
    }

    public void setCheckUpDate(Date checkUpDate) {
        this.checkUpDate = checkUpDate;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }
}
