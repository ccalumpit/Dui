/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.FactoryMethod;

import com.mycompany.nihao_labact1.Data.Objects.Task;

/**
 *
 * @author pc1
 */
public class PriorityTask extends Task {

    private String priorityLevel; //"High", "Medium", "Low"

    public PriorityTask(Task base, String priorityLevel) {
        super(base.getId(), base.getUserId(), base.getTitle(), base.getNotes(),
              base.getCreatedAt(), base.getDeadline(), base.getFolderId(),
              base.getFolderName(), base.isReminderSent());
        this.priorityLevel = priorityLevel;
        setType("Priority");         
        setExtraInfo(priorityLevel);
    }

    public String getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(String priorityLevel) {
        this.priorityLevel = priorityLevel;
         setExtraInfo(priorityLevel);
    }
}
