/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.Adapter;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
/**
 *
 * @author debij
 */
public class ReminderService {

    private final NotificationService notifier;

    public ReminderService(NotificationService notifier) {
        this.notifier = notifier;
    }

    public void remindUser(String userEmail, String taskName, String dueDate) {
        String subject = "Reminder: Task Due Soon - " + taskName;
        String body = "Hello!\n\nYour task '" + taskName
                + "' is due on " + dueDate + ".\nPlease make sure to complete it.\n\n"
                + "你好！\n\n你的任务 '" + taskName
                + "' 务截止日期为 " + dueDate + ".\n请务必完成。\n\n- Ni Hao: Dui";
        notifier.send(userEmail, subject, body);
    }
}
