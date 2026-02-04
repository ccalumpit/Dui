/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.FactoryMethod.FilterFactory;

import com.mycompany.nihao_labact1.Data.Strategy.Filters.AllTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.AlphabeticalFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.DeadlineFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.PriorityTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.RecurringTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.SimpleTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.TaskFilterStrategy;

/**
 *
 * @author User
 */
public class TaskFilterFactory {
    public static TaskFilterStrategy createStrategy(String mainFilter, String subFilter) {
        switch (mainFilter) {
            case "Task Types":
                return createTaskTypeStrategy(subFilter);
            case "Deadline":
                return new DeadlineFilter(subFilter);
            case "Alphabetical":
                return new AlphabeticalFilter(subFilter);
            default:
                return new AllTaskFilter(); // Default to all tasks
        }
    }

    private static TaskFilterStrategy createTaskTypeStrategy(String subFilter) {
        switch (subFilter) {
            case "Simple":
                return new SimpleTaskFilter();
            case "Recurring":
                return new RecurringTaskFilter();
            case "Priority":
                return new PriorityTaskFilter();
            case "All Types":
            default:
                return new AllTaskFilter();
        }
    }
}
