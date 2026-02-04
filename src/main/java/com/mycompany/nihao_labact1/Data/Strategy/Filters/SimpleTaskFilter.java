/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Strategy.Filters;

import com.mycompany.nihao_labact1.Data.FactoryMethod.SimpleTask;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Data.Strategy.TaskFilterStrategy;
import java.util.List;

/**
 *
 * @author debij
 */
public class SimpleTaskFilter implements TaskFilterStrategy {
    @Override
    public List<Task> filter(List<Task> tasks) {
        return tasks.stream()
                .filter(t -> t instanceof SimpleTask)
                .toList();
    }
}
