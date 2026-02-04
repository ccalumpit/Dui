/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.DAOs;

import com.mycompany.nihao_labact1.Data.FactoryMethod.RecurringTask;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import java.util.List;
/**
 *
 * @author debij
 */
public interface TaskDAO {

    boolean addTask(Task task);

    List<Task> getTasksByUser(int userId);

    List<Task> getTasksByFolder(int userId, int folderId); // NEW METHOD

    boolean deleteTask(int taskId);

    boolean markReminderSent(int taskId);
    
    boolean updateTask(Task task);
    
    boolean markTaskCompleted(int taskId);
    
    List<Task> getCompletedTasksByUser(int userId);
    
    boolean markTaskIncomplete(int taskId);
    
    List<Task> getMissedTasksByUser(int userId);
    
    List<Task> getTodaysTasksByUser(int userId);
    
    boolean updateRecurringTask(RecurringTask task);

    List<RecurringTask> getRecurringTasksByUser(int userId);
    
    boolean checkAndRescheduleRecurringTasks(int userId);
}
