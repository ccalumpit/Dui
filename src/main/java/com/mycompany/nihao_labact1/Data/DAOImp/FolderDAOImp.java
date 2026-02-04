/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.DAOImp;

import com.mycompany.nihao_labact1.Data.DAOs.FolderDAO;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author debij
 */
public class FolderDAOImp implements FolderDAO {

    @Override
    public boolean insert(Folder folder) {
        String sql = "INSERT INTO folders (user_id, name, parent_id, description) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, folder.getUserId());
            ps.setString(2, folder.getName());

            if (folder.getParentId() != null) {
                ps.setInt(3, folder.getParentId());
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
            }

            if (folder.getDescription() != null && !folder.getDescription().isEmpty()) {
                ps.setString(4, folder.getDescription());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }

            int rows = ps.executeUpdate();
            if (rows == 0) {
                return false;
            }

            // Optionally retrieve generated id
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    folder.setId(keys.getInt(1));
                }
            }

            System.out.println("✅ Folder added: " + folder.getName() + (folder.getParentId() != null ? " (subfolder)" : " (root)"));
            return true;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("⚠️ Folder already exists (unique constraint): " + folder.getName());
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean delete(int userId, String folderName) {
        String sql = "DELETE FROM folders WHERE user_id = ? AND name = ?";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, folderName);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Folder> getAllByUserId(int userId) {
        List<Folder> folders = new ArrayList<>();
        String sql = "SELECT id, user_id, parent_id, name, description, created_at FROM folders WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Integer parentId = rs.getObject("parent_id", Integer.class);
                    Timestamp ts = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
                    folders.add(new Folder(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            parentId,
                            rs.getString("name"),
                            createdAt,
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return folders;
    }

    @Override
    public List<Folder> getRootFolders(int userId) {
        List<Folder> folders = new ArrayList<>();
        String sql = "SELECT id, user_id, parent_id, name, description, created_at FROM folders WHERE user_id = ? AND parent_id IS NULL ORDER BY name";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
                    folders.add(new Folder(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            null,
                            rs.getString("name"),
                            createdAt,
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return folders;
    }

    @Override
    public List<Folder> getSubfolders(int userId, int parentId) {
        List<Folder> folders = new ArrayList<>();
        String sql = "SELECT id, user_id, parent_id, name, description, created_at FROM folders WHERE user_id = ? AND parent_id = ? ORDER BY name";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, parentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
                    folders.add(new Folder(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getObject("parent_id", Integer.class),
                            rs.getString("name"),
                            createdAt,
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return folders;
    }

    @Override
    public int getIdByName(int userId, String folderName) {
        String sql = "SELECT id FROM folders WHERE user_id = ? AND name = ?";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, folderName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public boolean folderExists(int userId, String folderName, Integer parentId) {
        // Counts rows where (parent_id = ? ) OR (parent_id IS NULL AND ? IS NULL)
        String sql = "SELECT COUNT(*) FROM folders WHERE user_id = ? AND name = ? "
                + "AND ( (parent_id = ?) OR (parent_id IS NULL AND ? IS NULL) )";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, folderName);

            if (parentId != null) {
                ps.setInt(3, parentId);
                ps.setInt(4, parentId);
            } else {
                ps.setNull(3, java.sql.Types.INTEGER);
                ps.setNull(4, java.sql.Types.INTEGER);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }
}
