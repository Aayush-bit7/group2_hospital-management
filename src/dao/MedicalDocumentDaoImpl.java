/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.MedicalDocument;

/**
 * Saves and reads patient documents. Every upload is kept as a new version.
 *
 * @author abhas
 */
public class MedicalDocumentDaoImpl implements MedicalDocumentDao {

    MySqlConnection mysql = new MySqlConnection();

    @Override
    public boolean addDocument(MedicalDocument document) {
        String sql = "INSERT INTO medical_document (user_id, document_name, version, file_name, file_data) "
                   + "SELECT ?, ?, COALESCE(MAX(version), 0) + 1, ?, ? "
                   + "FROM medical_document WHERE user_id = ? AND document_name = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, document.getUserId());
            pstm.setString(2, document.getDocumentName());
            pstm.setString(3, document.getFileName());
            pstm.setBytes(4, document.getFileData());
            pstm.setInt(5, document.getUserId());
            pstm.setString(6, document.getDocumentName());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<MedicalDocument> getDocumentsByPatient(int userId) {
        List<MedicalDocument> documents = new ArrayList<>();
        String sql = "SELECT document_id, user_id, document_name, version, file_name, "
                   + "DATE_FORMAT(uploaded_at, '%Y-%m-%d') AS uploaded_date "
                   + "FROM medical_document WHERE user_id = ? ORDER BY document_name, version DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    MedicalDocument document = new MedicalDocument();
                    document.setDocumentId(rs.getInt("document_id"));
                    document.setUserId(rs.getInt("user_id"));
                    document.setDocumentName(rs.getString("document_name"));
                    document.setVersion(rs.getInt("version"));
                    document.setFileName(rs.getString("file_name"));
                    document.setUploadedAt(rs.getString("uploaded_date"));
                    documents.add(document);
                }
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return documents;
    }

    @Override
    public byte[] getFileData(int documentId) {
        String sql = "SELECT file_data FROM medical_document WHERE document_id = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, documentId);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return rs.getBytes("file_data");
                }
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return null;
    }
}