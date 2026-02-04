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
public class SimpleTask extends Task {

    public SimpleTask(Task base) {
        super(base.getId(), base.getUserId(), base.getTitle(), base.getNotes(),
              base.getCreatedAt(), base.getDeadline(), base.getFolderId(),
              base.getFolderName(), base.isReminderSent());
        setType("Simple");     
        setExtraInfo("");
    }
}
