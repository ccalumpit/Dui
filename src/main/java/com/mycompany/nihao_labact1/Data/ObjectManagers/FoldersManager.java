/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.ObjectManagers;
import com.mycompany.nihao_labact1.Data.DAOImp.FolderDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.FolderDAO;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import java.sql.*;
import java.util.*;
/**
 *
 * @author User
 */
public class FoldersManager {

    private FolderDAO folderDAO = new FolderDAOImp();

    // Backwards compatible: create root folder without providing parent or description
    public boolean addFolder(int userId, String folderName) {
        return addFolder(userId, folderName, null, null);
    }

    // Backwards compatible: create with parent but no description
    public boolean addFolder(int userId, String folderName, Integer parentFolderId) {
        return addFolder(userId, folderName, parentFolderId, null);
    }

    // Main method with parent and optional description support
    public boolean addFolder(int userId, String folderName, Integer parentFolderId, String description) {
        // Validate name not empty
        if (folderName == null || folderName.trim().isEmpty()) {
            return false;
        }

        // Normalize name (optional): trim and optionally title-case according to your earlier spec
        String normalized = folderName.trim();

        // Check if folder already exists with same name and parent
        if (folderDAO.folderExists(userId, normalized, parentFolderId)) {
            return false;
        }

        Folder folder = new Folder(userId, normalized, parentFolderId, description);
        return folderDAO.insert(folder);
    }

    public boolean deleteFolder(int userId, String folderName) {
        return folderDAO.delete(userId, folderName);
    }

    public List<Folder> getFolders(int userId) {
        return folderDAO.getAllByUserId(userId);
    }

    public List<Folder> getRootFolders(int userId) {
        return folderDAO.getRootFolders(userId);
    }

    public List<Folder> getSubfolders(int userId, int parentId) {
        return folderDAO.getSubfolders(userId, parentId);
    }

    public int getFolderIdByName(int userId, String folderName) {
        return folderDAO.getIdByName(userId, folderName);
    }

    // Helper
    public boolean isFolderNameUnique(int userId, String folderName, Integer parentId) {
        return !folderDAO.folderExists(userId, folderName, parentId);
    }
}
