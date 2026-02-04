/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.FactoryMethod;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import java.time.LocalDateTime;
/**
 *
 * @author pc1
 */
public class TaskFactory {

    public static Task createTask(String type, int userId, String title, String notes,
            LocalDateTime deadline, Integer folderId, String folderName,
            String extraInfo) {

        Task base = new Task.Builder()
                .userId(userId)
                .title(title)
                .notes(notes)
                .deadline(deadline)
                .folderId(folderId)
                .folderName(folderName)
                .build();

        switch (type.toLowerCase()) {
            case "recurring":
                RecurringTask recurringTask = new RecurringTask(base, extraInfo);
                // Set the first occurrence to today (or the deadline if specified)
                LocalDateTime firstOccurrence = deadline != null ? deadline : LocalDateTime.now();
                recurringTask.setNextOccurrence(firstOccurrence);
                System.out.println("🔁 Created recurring task: " + title
                        + " with next occurrence: " + firstOccurrence); // DEBUG
                return recurringTask;
            case "priority":
                return new PriorityTask(base, extraInfo);
            default:
                return new SimpleTask(base);
        }
    }

    //Create a task from database data (for loading existing tasks)
    public static Task createTaskFromDatabase(String type, int id, int userId, String title,
            String notes, LocalDateTime createdAt,
            LocalDateTime deadline, Integer folderId,
            String folderName, boolean reminderSent,
            boolean completed, String extraInfo,
            LocalDateTime nextOccurrence,
            LocalDateTime lastCompleted) {
        Task base = new Task(id, userId, title, notes, createdAt, deadline,
                folderId, folderName, reminderSent);
        base.setCompleted(completed);

        switch (type.toLowerCase()) {
            case "recurring":
                RecurringTask recurringTask = new RecurringTask(base, extraInfo);
                if (nextOccurrence != null) {
                    recurringTask.setNextOccurrence(nextOccurrence);
                }
                if (lastCompleted != null) {
                    recurringTask.setLastCompleted(lastCompleted);
                }
                return recurringTask;

            case "priority":
                return new PriorityTask(base, extraInfo);

            default:
                return new SimpleTask(base);
        }
    }
}