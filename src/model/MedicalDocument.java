/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * One version of a patient's document (medical_document table).
 *
 * @author abhas
 */
public class MedicalDocument {

    private int documentId;
    private int userId;
    private String documentName;
    private int version;
    private String fileName;
    private byte[] fileData;
    private String uploadedAt;

    public MedicalDocument() {
    }

    public MedicalDocument(int userId, String documentName, String fileName, byte[] fileData) {
        this.userId = userId;
        this.documentName = documentName;
        this.fileName = fileName;
        this.fileData = fileData;
    }

    public int getDocumentId() { return documentId; }
    public void setDocumentId(int documentId) { this.documentId = documentId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }

    public String getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(String uploadedAt) { this.uploadedAt = uploadedAt; }
}