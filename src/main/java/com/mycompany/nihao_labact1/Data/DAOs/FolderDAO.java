/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.DAOs;

import com.mycompany.nihao_labact1.Data.Objects.Folder;
import java.util.List;

/**
 *
 * @author debij
 */
public interface FolderDAO {

    boolean insert(Folder folder);

    boolean delete(int userId, String folderName);

    List<Folder> getAllByUserId(int userId);

    List<Folder> getRootFolders(int userId);

    List<Folder> getSubfolders(int userId, int parentId);

    int getIdByName(int userId, String folderName);

    boolean folderExists(int userId, String folderName, Integer parentId);
}
