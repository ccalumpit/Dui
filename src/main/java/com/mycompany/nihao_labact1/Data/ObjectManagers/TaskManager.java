/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.ObjectManagers;
import com.mycompany.nihao_labact1.Data.Adapter.JavaMailAdapter;
import com.mycompany.nihao_labact1.Data.Adapter.NotificationService;
import com.mycompany.nihao_labact1.Data.Adapter.ReminderService;
import com.mycompany.nihao_labact1.Data.DAOImp.TaskDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.FactoryMethod.RecurringTask;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Data.Objects.User;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import java.sql.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
/**
 *
 * @author User
 */
public class TaskManager {

    private static final TaskDAO taskDAO = new TaskDAOImp();

    public static boolean addTask(Task task) {
        return taskDAO.addTask(task);
    }

    public static List<Task> loadTasks(int userId) {
        return taskDAO.getTasksByUser(userId);
    }

    public static boolean deleteTask(int taskId) {
        return taskDAO.deleteTask(taskId);
    }

    public static boolean markTaskCompleted(int taskId) {
        return taskDAO.markTaskCompleted(taskId);
    }

    public static boolean markTaskIncomplete(int taskId) {
        return taskDAO.markTaskIncomplete(taskId);
    }

    public static List<Task> getCompletedTasks(int userId) {
        return taskDAO.getCompletedTasksByUser(userId);
    }

    public static List<Task> getMissedTasks(int userId) {
        return taskDAO.getMissedTasksByUser(userId);
    }

    public static List<Task> getTasksByFolder(int userId, int folderId) {
        return taskDAO.getTasksByFolder(userId, folderId);
    }
    
    public static List<Task> getTodaysTasks(int userId) {
        return taskDAO.getTodaysTasksByUser(userId);
    }
    
    public static boolean updateTask(Task task) {
        return taskDAO.updateTask(task);
    }

    public static void checkAndSendReminders() {
        User currentUser = UserManager.getCurrentUser();
        if (currentUser == null) {
            System.out.println("⚠️ No user logged in — skipping reminder check.");
            return;
        }

        List<Task> tasks = taskDAO.getTasksByUser(currentUser.getId());

        String senderEmail = "nihaodui73@gmail.com";
        String appPassword = "rwwjivjljhiouydu";

        NotificationService mailAdapter = new JavaMailAdapter(senderEmail, appPassword);
        ReminderService reminderService = new ReminderService(mailAdapter);

        for (Task t : tasks) {
            if (t.getDeadline() != null && !t.isReminderSent()) {
                long hoursUntilDeadline = Duration.between(LocalDateTime.now(), t.getDeadline()).toHours();

                if (hoursUntilDeadline <= 24 && hoursUntilDeadline >= 0) {
                    String dueDate = t.getDeadline().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
                    reminderService.remindUser(currentUser.getEmail(), t.getTitle(), dueDate);

                    taskDAO.markReminderSent(t.getId());
                    System.out.println("Reminder sent for: " + t.getTitle());
                }
            }
        }
    }
    public static boolean completeTask(Task task) {
        if (task instanceof RecurringTask) {
            RecurringTask recurringTask = (RecurringTask) task;
            recurringTask.markCompletedAndReschedule();

            TaskDAO dao = new TaskDAOImp();
            return dao.updateRecurringTask(recurringTask);
        } else {
            task.setCompleted(true);
            TaskDAO dao = new TaskDAOImp();
            return dao.markTaskCompleted(task.getId());
        }
    }
}
