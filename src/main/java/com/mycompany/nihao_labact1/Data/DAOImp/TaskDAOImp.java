/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.DAOImp;

import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.FactoryMethod.RecurringTask;
import com.mycompany.nihao_labact1.Data.FactoryMethod.TaskFactory;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author debij
 */
public class TaskDAOImp implements TaskDAO {

    @Override
    public boolean addTask(Task task) {
        String sql = "INSERT INTO tasks (user_id, title, notes, deadline, folder_id, reminder_sent, task_type, extra_info, next_occurrence, last_completed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, task.getUserId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getNotes());

            if (task.getDeadline() != null) {
                ps.setTimestamp(4, Timestamp.valueOf(task.getDeadline()));
            } else {
                ps.setNull(4, Types.TIMESTAMP);
            }

            if (task.getFolderId() != null && task.getFolderId() > 0) {
                ps.setInt(5, task.getFolderId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            ps.setBoolean(6, task.isReminderSent());
            ps.setString(7, task.getType());
            ps.setString(8, task.getExtraInfo());

            // Handle recurring task fields
            if (task instanceof RecurringTask) {
                RecurringTask recurringTask = (RecurringTask) task;
                if (recurringTask.getNextOccurrence() != null) {
                    ps.setTimestamp(9, Timestamp.valueOf(recurringTask.getNextOccurrence()));
                } else {
                    ps.setNull(9, Types.TIMESTAMP);
                }
                if (recurringTask.getLastCompleted() != null) {
                    ps.setTimestamp(10, Timestamp.valueOf(recurringTask.getLastCompleted()));
                } else {
                    ps.setNull(10, Types.TIMESTAMP);
                }
            } else {
                ps.setNull(9, Types.TIMESTAMP);
                ps.setNull(10, Types.TIMESTAMP);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error adding task: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Task> getTasksByUser(int userId) {
        // First, check if any recurring tasks need rescheduling
        checkAndRescheduleRecurringTasks(userId);

        List<Task> tasks = new ArrayList<>();
        String sql = """
            SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
                   t.deadline, t.folder_id, f.name AS folder_name, 
                   t.reminder_sent, t.task_type, t.extra_info,
                   t.next_occurrence, t.last_completed, t.completed
            FROM tasks t
            LEFT JOIN folders f ON t.folder_id = f.id
            WHERE t.user_id = ? AND t.completed = FALSE
            ORDER BY t.created_at DESC
            """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = buildTaskFromResultSet(rs);

                // For recurring tasks, only show if next_occurrence is today or in past
                if (task instanceof RecurringTask) {
                    RecurringTask recurringTask = (RecurringTask) task;
                    if (recurringTask.shouldShowToday()) {
                        tasks.add(task);
                    }
                } else {
                    // Regular tasks - show all incomplete ones
                    tasks.add(task);
                }
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading tasks: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }

    @Override
    public boolean deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error deleting task: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean markReminderSent(int taskId) {
        String sql = "UPDATE tasks SET reminder_sent = TRUE WHERE id = ?";

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error marking reminder as sent: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Task> getTasksByFolder(int userId, int folderId) {
        List<Task> tasks = new ArrayList<>();
        String sql = """
        SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
               t.deadline, t.folder_id, f.name AS folder_name, 
               t.reminder_sent, t.task_type, t.extra_info,
               t.next_occurrence, t.last_completed
        FROM tasks t
        LEFT JOIN folders f ON t.folder_id = f.id
        WHERE t.user_id = ? 
          AND t.folder_id = ?
          AND (t.completed = FALSE OR t.completed IS NULL)
        ORDER BY t.created_at DESC
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, folderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = buildTaskFromResultSet(rs);

                // Apply same filtering logic as getTasksByUser
                if (task instanceof RecurringTask) {
                    RecurringTask recurringTask = (RecurringTask) task;
                    if (recurringTask.shouldShowToday()) {
                        tasks.add(task);
                    }
                } else {
                    if (task.getDeadline() == null || !task.getDeadline().isBefore(LocalDateTime.now())) {
                        tasks.add(task);
                    }
                }
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading tasks by folder: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }

    @Override
    public boolean markTaskCompleted(int taskId) {
        // First, check if this is a recurring task
        Task task = getTaskById(taskId);

        if (task instanceof RecurringTask) {
            // For recurring tasks, we don't mark as completed in the traditional sense
            // Instead, we update the recurrence fields
            return handleRecurringTaskCompletion((RecurringTask) task);
        } else {
            // Regular task completion
            String sql = "UPDATE tasks SET completed = TRUE WHERE id = ?";
            try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, taskId);
                int rowsAffected = ps.executeUpdate();
                System.out.println("🔄 Mark completed - Rows affected: " + rowsAffected);
                return rowsAffected > 0;
            } catch (SQLException | ClassNotFoundException e) {
                System.err.println("❌ Error marking task as completed: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
    }

    private boolean handleRecurringTaskCompletion(RecurringTask task) {
        String sql = "UPDATE tasks SET last_completed = ?, next_occurrence = ?, completed = FALSE WHERE id = ?";

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            // Set last_completed to now
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));

            // Calculate and set next occurrence
            LocalDateTime nextOccurrence = task.calculateNextOccurrence(LocalDateTime.now());
            ps.setTimestamp(2, Timestamp.valueOf(nextOccurrence));

            ps.setInt(3, task.getId());

            int rowsAffected = ps.executeUpdate();
            System.out.println("🔄 Recurring task completion handled - Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error handling recurring task completion: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private Task getTaskById(int taskId) {
        String sql = """
        SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
               t.deadline, t.folder_id, 
               t.reminder_sent, t.task_type, t.extra_info,
               t.next_occurrence, t.last_completed, t.completed
        FROM tasks t
        WHERE t.id = ?
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return buildTaskFromResultSet(rs);
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error getting task by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Task> getCompletedTasksByUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = """
        SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
               t.deadline, t.folder_id, f.name AS folder_name, 
               t.reminder_sent, t.task_type, t.extra_info,
               t.next_occurrence, t.last_completed, t.completed
        FROM tasks t
        LEFT JOIN folders f ON t.folder_id = f.id
        WHERE t.user_id = ? AND (
            t.completed = TRUE 
            OR (t.task_type = 'Recurring' AND t.last_completed IS NOT NULL)
        )
        ORDER BY t.last_completed DESC
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = buildTaskFromResultSet(rs);
                tasks.add(task);
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading completed tasks: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }

    @Override
    public boolean markTaskIncomplete(int taskId) {
        String sql = "UPDATE tasks SET completed = FALSE WHERE id = ?";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error marking task as incomplete: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Task> getMissedTasksByUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = """
        SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
               t.deadline, t.folder_id, f.name AS folder_name, 
               t.reminder_sent, t.task_type, t.extra_info,
               t.next_occurrence, t.last_completed
        FROM tasks t
        LEFT JOIN folders f ON t.folder_id = f.id
        WHERE t.user_id = ? 
          AND t.completed = FALSE 
          AND t.deadline IS NOT NULL 
          AND t.deadline < NOW()
          AND t.task_type != 'Recurring'
        ORDER BY t.deadline DESC
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            System.out.println("🔍 Executing missed tasks query for user: " + userId);

            while (rs.next()) {
                System.out.println("❌ Found missed task: " + rs.getString("title"));
                tasks.add(buildTaskFromResultSet(rs));
            }

            System.out.println("📊 Total missed tasks loaded: " + tasks.size());

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading missed tasks: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }

    /**
     * Helper method to build a Task object from a ResultSet Reduces code
     * duplication across all query methods
     */
    private Task buildTaskFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        String title = rs.getString("title");
        String notes = rs.getString("notes");

        LocalDateTime createdAt = null;
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        if (createdAtTs != null) {
            createdAt = createdAtTs.toLocalDateTime();
        }

        LocalDateTime deadline = null;
        Timestamp deadlineTs = rs.getTimestamp("deadline");
        if (deadlineTs != null) {
            deadline = deadlineTs.toLocalDateTime();
        }

        Integer folderId = (Integer) rs.getObject("folder_id");
        String folderName = null;
        try {
            folderName = rs.getString("folder_name"); // This might be null if column doesn't exist
        } catch (SQLException e) {
            // folder_name column doesn't exist in this result set, that's okay
            folderName = null;
        }

        boolean reminderSent = rs.getBoolean("reminder_sent");
        String type = rs.getString("task_type");
        String extraInfo = rs.getString("extra_info");

        // Get recurring task specific fields
        LocalDateTime nextOccurrence = null;
        Timestamp nextOccTs = rs.getTimestamp("next_occurrence");
        if (nextOccTs != null) {
            nextOccurrence = nextOccTs.toLocalDateTime();
        }

        LocalDateTime lastCompleted = null;
        Timestamp lastCompTs = rs.getTimestamp("last_completed");
        if (lastCompTs != null) {
            lastCompleted = lastCompTs.toLocalDateTime();
        }

        // Get completed status
        boolean completed = false;
        try {
            completed = rs.getBoolean("completed");
        } catch (SQLException e) {
            // completed column might not exist in some queries
            completed = false;
        }

        // Create task using factory
        Task task = TaskFactory.createTaskFromDatabase(
                type != null ? type : "Simple",
                id,
                userId,
                title,
                notes,
                createdAt,
                deadline,
                folderId,
                folderName,
                reminderSent,
                completed,
                extraInfo,
                nextOccurrence,
                lastCompleted
        );

        return task;
    }
    
    @Override
    public boolean updateTask(Task task) {
        String sql = """
        UPDATE tasks 
        SET title = ?, notes = ?, deadline = ?, folder_id = ?, 
            task_type = ?, extra_info = ?
        WHERE id = ? AND user_id = ?
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, task.getTitle());
            ps.setString(2, task.getNotes());

            // Set deadline (can be null)
            if (task.getDeadline() != null) {
                ps.setTimestamp(3, Timestamp.valueOf(task.getDeadline()));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }

            // Set folder_id (can be null)
            if (task.getFolderId() != null && task.getFolderId() > 0) {
                ps.setInt(4, task.getFolderId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            // Set task type and extra info based on task type
            String taskType = task.getType();
            String extraInfo = task.getExtraInfo();

            ps.setString(5, taskType);
            ps.setString(6, extraInfo);

            ps.setInt(7, task.getId());
            ps.setInt(8, task.getUserId());

            int rowsAffected = ps.executeUpdate();
            System.out.println("🔄 Update task - Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error updating task: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public List<Task> getTodaysTasksByUser(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = """
        SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
               t.deadline, t.folder_id, f.name AS folder_name, 
               t.reminder_sent, t.task_type, t.extra_info,
               t.next_occurrence, t.last_completed
        FROM tasks t
        LEFT JOIN folders f ON t.folder_id = f.id
        WHERE t.user_id = ? 
          AND t.completed = FALSE 
          AND (
              (t.deadline IS NOT NULL AND DATE(t.deadline) = CURDATE())
              OR 
              (t.task_type = 'Recurring' AND t.next_occurrence IS NOT NULL AND DATE(t.next_occurrence) <= CURDATE())
          )
        ORDER BY t.deadline ASC
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            System.out.println("🔍 Executing today's tasks query for user: " + userId);

            while (rs.next()) {
                System.out.println("📅 Found today's task: " + rs.getString("title"));
                tasks.add(buildTaskFromResultSet(rs));
            }

            System.out.println("📊 Total today's tasks loaded: " + tasks.size());

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading today's tasks: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }

    @Override
    public boolean updateRecurringTask(RecurringTask task) {
        String sql = "UPDATE tasks SET last_completed = ?, next_occurrence = ? WHERE id = ?";

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            if (task.getLastCompleted() != null) {
                ps.setTimestamp(1, Timestamp.valueOf(task.getLastCompleted()));
            } else {
                ps.setNull(1, Types.TIMESTAMP);
            }

            if (task.getNextOccurrence() != null) {
                ps.setTimestamp(2, Timestamp.valueOf(task.getNextOccurrence()));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }

            ps.setInt(3, task.getId());

            int rowsAffected = ps.executeUpdate();
            System.out.println("🔄 Update recurring task - Rows affected: " + rowsAffected);
            return rowsAffected > 0;

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error updating recurring task: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<RecurringTask> getRecurringTasksByUser(int userId) {
        List<RecurringTask> tasks = new ArrayList<>();
        String sql = """
        SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
               t.deadline, t.folder_id, f.name AS folder_name, 
               t.reminder_sent, t.task_type, t.extra_info,
               t.next_occurrence, t.last_completed
        FROM tasks t
        LEFT JOIN folders f ON t.folder_id = f.id
        WHERE t.user_id = ? AND t.task_type = 'Recurring'
        ORDER BY t.next_occurrence ASC
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = buildTaskFromResultSet(rs);
                if (task instanceof RecurringTask) {
                    tasks.add((RecurringTask) task);
                }
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading recurring tasks: " + e.getMessage());
            e.printStackTrace();
        }

        return tasks;
    }
    
    @Override
    public boolean checkAndRescheduleRecurringTasks(int userId) {
        List<RecurringTask> completedRecurringTasks = getCompletedRecurringTasks(userId);
        LocalDateTime now = LocalDateTime.now();
        boolean anyRescheduled = false;

        for (RecurringTask task : completedRecurringTasks) {
            if (task.getNextOccurrence() != null
                    && !task.getNextOccurrence().isAfter(now)) {

                // Time to reschedule - mark as incomplete and update next occurrence
                if (markTaskIncomplete(task.getId())) {
                    task.calculateNextOccurrence(LocalDateTime.now());
                    updateRecurringTask(task);
                    anyRescheduled = true;
                    System.out.println("🔄 Rescheduled recurring task: " + task.getTitle()
                            + " for: " + task.getNextOccurrence());
                }
            }
        }
        return anyRescheduled;
    }
    
    private List<RecurringTask> getCompletedRecurringTasks(int userId) {
        List<RecurringTask> tasks = new ArrayList<>();
        String sql = """
            SELECT t.id, t.user_id, t.title, t.notes, t.created_at, 
                   t.deadline, t.folder_id, f.name AS folder_name, 
                   t.reminder_sent, t.task_type, t.extra_info,
                   t.next_occurrence, t.last_completed
            FROM tasks t
            LEFT JOIN folders f ON t.folder_id = f.id
            WHERE t.user_id = ? 
              AND t.completed = TRUE 
              AND t.task_type = 'Recurring'
            """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = buildTaskFromResultSet(rs);
                if (task instanceof RecurringTask) {
                    tasks.add((RecurringTask) task);
                }
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error loading completed recurring tasks: " + e.getMessage());
            e.printStackTrace();
        }
        return tasks;
    }
}
