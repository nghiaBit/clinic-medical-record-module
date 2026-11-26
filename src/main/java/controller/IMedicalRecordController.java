package controller;

import model.Client;
import model.Doctor;
import model.MedicalRecord;

import java.util.Date;
import java.util.List;

/**
 * Giao diện điều khiển nghiệp vụ IMedicalRecordController theo Biểu đồ thành phần (Hình 3.15).
 */
public interface IMedicalRecordController {
    Doctor authenticateDoctor(String username, String password);

    List<MedicalRecord> getRecentRecords(int limit);

    List<MedicalRecord> searchRecord(String keyword, Integer clientID, Integer doctorID, Date checkUpDate);

    Date validateSearchParams(String dateText);

    MedicalRecord getRecordDetail(int recordID, Doctor currentDoctor);

    Client loadClientInfo(int clientID);

    Doctor loadDoctorInfo(int doctorID);

    List<Client> getAllClients();

    List<Doctor> getAllDoctors();

    boolean createMedicalRecord(MedicalRecord record, Doctor currentDoctor);

    boolean updateMedicalRecord(int recordID, MedicalRecord updatedData, Doctor currentDoctor);

    boolean deleteMedicalRecord(int recordID, Doctor currentDoctor);

    boolean validateRecordData(MedicalRecord record);

    boolean checkDoctorPermission(Doctor currentDoctor);
}
