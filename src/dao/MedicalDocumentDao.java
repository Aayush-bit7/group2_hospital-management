/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

import java.util.List;
import model.MedicalDocument;

/**
 * What the documents tab can do with the database.
 *
 * @author abhas
 */
public interface MedicalDocumentDao {

    boolean addDocument(MedicalDocument document);

    List<MedicalDocument> getDocumentsByPatient(int userId);

    byte[] getFileData(int documentId);
}
