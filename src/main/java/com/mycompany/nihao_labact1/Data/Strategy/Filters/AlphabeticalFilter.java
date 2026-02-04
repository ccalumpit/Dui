/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Strategy.Filters;

import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Data.Strategy.TaskFilterStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class AlphabeticalFilter implements TaskFilterStrategy {

    private String alphabeticalFilter;

    public AlphabeticalFilter(String alphabeticalFilter) {
        this.alphabeticalFilter = alphabeticalFilter;
    }

    @Override
    public List<Task> filter(List<Task> tasks) {
        List<Task> sortedTasks = new ArrayList<>(tasks);

        if ("A-Z".equals(alphabeticalFilter)) {
            sortedTasks.sort((t1, t2) -> t1.getTitle().compareToIgnoreCase(t2.getTitle()));
        } else if ("Z-A".equals(alphabeticalFilter)) {
            sortedTasks.sort((t1, t2) -> t2.getTitle().compareToIgnoreCase(t1.getTitle()));
        }

        return sortedTasks;
    }
}
