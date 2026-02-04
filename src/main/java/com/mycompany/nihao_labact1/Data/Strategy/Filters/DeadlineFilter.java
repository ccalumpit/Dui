/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Strategy.Filters;

import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Data.Strategy.TaskFilterStrategy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class DeadlineFilter implements TaskFilterStrategy {

    private String deadlineFilter;

    public DeadlineFilter(String deadlineFilter) {
        this.deadlineFilter = deadlineFilter;
    }

    @Override
    public List<Task> filter(List<Task> tasks) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.toLocalDate().atStartOfDay();
        LocalDateTime endOfToday = startOfToday.plusDays(1).minusSeconds(1);
        LocalDateTime startOfTomorrow = startOfToday.plusDays(1);
        LocalDateTime endOfTomorrow = startOfTomorrow.plusDays(1).minusSeconds(1);
        LocalDateTime endOfWeek = startOfToday.plusWeeks(1).minusSeconds(1);

        List<Task> filteredTasks = tasks.stream()
                .filter(task -> {
                    LocalDateTime deadline = task.getDeadline();

                    if (deadline == null) {
                        return "No Deadline".equals(deadlineFilter);
                    }

                    switch (deadlineFilter) {
                        case "Ascending":
                        case "Descending":
                            return true; // These are sorting, not filtering
                        case "Today":
                            return !deadline.isBefore(startOfToday) && !deadline.isAfter(endOfToday);
                        case "Tomorrow":
                            return !deadline.isBefore(startOfTomorrow) && !deadline.isAfter(endOfTomorrow);
                        case "This Week":
                            return !deadline.isBefore(startOfToday) && !deadline.isAfter(endOfWeek);
                        case "Overdue":
                            return deadline.isBefore(now);
                        case "No Deadline":
                            return false;
                        default:
                            return true;
                    }
                })
                .collect(Collectors.toList());

        // Apply sorting for ascending/descending
        if ("Ascending".equals(deadlineFilter)) {
            filteredTasks.sort((t1, t2) -> {
                LocalDateTime d1 = t1.getDeadline();
                LocalDateTime d2 = t2.getDeadline();

                // Handle null deadlines
                if (d1 == null && d2 == null) {
                    return 0;
                }
                if (d1 == null) {
                    return 1; // Nulls at the end
                }
                if (d2 == null) {
                    return -1; // Nulls at the end
                }
                return d1.compareTo(d2);
            });
        } else if ("Descending".equals(deadlineFilter)) {
            filteredTasks.sort((t1, t2) -> {
                LocalDateTime d1 = t1.getDeadline();
                LocalDateTime d2 = t2.getDeadline();

                // Handle null deadlines
                if (d1 == null && d2 == null) {
                    return 0;
                }
                if (d1 == null) {
                    return 1; // Nulls at the end
                }
                if (d2 == null) {
                    return -1; // Nulls at the end
                }
                return d2.compareTo(d1);
            });
        }

        return filteredTasks;
    }
}
