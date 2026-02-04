/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Objects;

import java.time.LocalDateTime;

public class Task {

    private int id;
    private int userId;
    private String title;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime deadline;
    private Integer folderId;
    private String folderName;
    private boolean reminderSent;
    private String type;       // "Simple", "Recurring", "Priority"
    private String extraInfo;  // "Weekly", "High"
    private boolean completed; // NEW: Completion status

    public Task() {
    }

    public Task(int id, int userId, String title, String notes, LocalDateTime createdAt,
            LocalDateTime deadline, Integer folderId, String folderName, boolean reminderSent) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.notes = notes;
        this.createdAt = createdAt;
        this.deadline = deadline;
        this.folderId = folderId;
        this.folderName = folderName;
        this.reminderSent = reminderSent;
        this.completed = false; // Default to not completed
    }

    // Builder pattern
    public static class Builder {

        private int id;
        private int userId;
        private String title;
        private String notes;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime deadline;
        private Integer folderId;
        private String folderName;
        private boolean reminderSent;
        private String type = "Simple";
        private String extraInfo = "";
        private boolean completed = false; // NEW: Default to not completed

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder userId(int userId) {
            this.userId = userId;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder deadline(LocalDateTime deadline) {
            this.deadline = deadline;
            return this;
        }

        public Builder folderId(Integer folderId) {
            this.folderId = folderId;
            return this;
        }

        public Builder folderName(String folderName) {
            this.folderName = folderName;
            return this;
        }

        public Builder reminderSent(boolean reminderSent) {
            this.reminderSent = reminderSent;
            return this;
        }

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder extraInfo(String extraInfo) {
            this.extraInfo = extraInfo;
            return this;
        }

        public Builder completed(boolean completed) {
            this.completed = completed;
            return this;
        }

        public Task build() {
            Task t = new Task();
            t.id = this.id;
            t.userId = this.userId;
            t.title = this.title;
            t.notes = this.notes;
            t.createdAt = this.createdAt;
            t.deadline = this.deadline;
            t.folderId = this.folderId;
            t.folderName = this.folderName;
            t.reminderSent = this.reminderSent;
            t.type = this.type;
            t.extraInfo = this.extraInfo;
            t.completed = this.completed; // NEW: Set completion status
            return t;
        }
    }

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public Integer getFolderId() {
        return folderId;
    }

    public void setFolderId(Integer folderId) {
        this.folderId = folderId;
    }

    public String getFolderName() {
        return folderName;
    }

    public void setFolderName(String folderName) {
        this.folderName = folderName;
    }

    public boolean isReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(boolean reminderSent) {
        this.reminderSent = reminderSent;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
    }

    // NEW: Completion status methods
    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
