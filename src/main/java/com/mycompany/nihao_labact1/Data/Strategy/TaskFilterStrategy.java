/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Strategy;

import com.mycompany.nihao_labact1.Data.Objects.Task;
import java.util.List;

/**
 *
 * @author debij
 */
public interface TaskFilterStrategy {
    List<Task> filter(List<Task> tasks);
}
