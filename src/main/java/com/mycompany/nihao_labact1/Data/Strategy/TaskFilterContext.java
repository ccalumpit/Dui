/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Strategy;

import com.mycompany.nihao_labact1.Data.Objects.Task;
import java.util.List;

/**
 *
 * @author debij
 */
public class TaskFilterContext {

    private TaskFilterStrategy strategy;

    public TaskFilterContext(TaskFilterStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(TaskFilterStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Task> execute(List<Task> tasks) {
        return strategy.filter(tasks);
    }
}
