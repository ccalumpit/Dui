/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Objects;

import java.time.LocalDateTime;

/**
 *
 * @author debij
 */
public class Folder {

    private int id;
    private int userId;
    private Integer parentId; // allow null for root-level
    private String name;
    private String description;
    private LocalDateTime createdAt;

    // Constructor for creating new folder with parent & description
    public Folder(int userId, String name, Integer parentId, String description) {
        this.userId = userId;
        this.name = name;
        this.parentId = parentId;
        this.description = description;
    }

    // Constructor for creating new folder without parent (root level)
    public Folder(int userId, String name, String description) {
        this(userId, name, null, description);
    }

    // Full constructor for DB reads
    public Folder(int id, int userId, Integer parentId, String name, LocalDateTime createdAt, String description) {
        this.id = id;
        this.userId = userId;
        this.parentId = parentId;
        this.name = name;
        this.createdAt = createdAt;
        this.description = description;
    }

    // Getters / Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper method to check if folder is root level
    public boolean isRootLevel() {
        return parentId == null;
    }

    @Override
    public String toString() {
        String desc = (description != null && !description.isEmpty()) ? " — " + description : "";
        return name + (isRootLevel() ? " (Root)" : "") + desc;
    }
}
