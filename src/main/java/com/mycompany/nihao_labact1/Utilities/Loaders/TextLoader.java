/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.Loaders;

/**
 *
 * @author tcanazares
 */

import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.FAQ;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.Feature;
import java.util.List;


import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.FAQ;

import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.Feature;

import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.Feature;

public class TextLoader {

    private static final TextLoader instance = new TextLoader();

    private TextLoader() {
    }

    public static TextLoader getInstance() {
        return instance;
    }

    private static final String WELCOME_MESSAGE
            = "NI HAO! Welcome to DUI! Your Efficient Task Tracking System";

    private static final String DESCRIPTION_TEXT
            = "DUI is a digital task tracking system designed to help users keep track of their daily tasks, "
            + "activities, and goals to meet. Its primary objective is to help users organize tasks, lists, "
            + "and deadlines more efficiently in a centralized platform.";

    public String getWelcomeMessage() {
        return WELCOME_MESSAGE;
    }

    public String getDescriptionText() {
        return DESCRIPTION_TEXT;
    }

    public String getLearnMoreText() {
        return "The word “Dui” is the romanization of the Chinese translation of “Yes”. "
                + "Dui is a task tracking system made by group Ni Hao as their final project.";
    }

    public List<Feature> getFeatureList() {
        return List.of(
                new Feature("Log-in / Sign-up System", "Secure access for users to create accounts and log in to their personalized dashboard."),
                new Feature("Add Task", "Create new tasks with titles, descriptions, and due dates to stay organized."),
                new Feature("Edit Task", "Modify existing tasks to update details, deadlines, or priorities."),
                new Feature("Delete Task", "Remove tasks that are no longer needed with a single click."),
                new Feature("Create Folder", "Group related tasks into folders for better organization and focus."),
                new Feature("Notifications", "Get timely reminders for upcoming tasks and important deadlines."),
                new Feature("Calendar Integration", "View tasks on a calendar grid for a clear visual timeline."),
                new Feature("Filter Options", "Sort and filter tasks by status, date, folder, or priority."),
                new Feature("Date Created", "Track when each task was added for better history and accountability."),
                new Feature("Dark Mode", "Switch to a sleek dark theme for reduced eye strain and better nighttime usability.")
        );
    }

    public List<FAQ> getFaqList() {
        return List.of(
                new FAQ("Is DUI free?", "Yes, it's completely free to use."),
                new FAQ("How do I sign up?", "Click the 'Sign Up Now!' button on the main page to create an account."),
                new FAQ("Can I organize tasks?", "Yes! You can create folders, add tasks, and schedule deadlines in the calendar."),
                new FAQ("Does it support Dark Mode?", "Yes, you can switch to Dark Mode for a more comfortable viewing experience by pressing the switch at the top right corner next to your profile picture in the home page."),
                new FAQ("Is there a calendar view?", "Yes, tasks are integrated into a calendar for easy scheduling."),
                new FAQ("Will I get notifications?", "Yes, you'll receive email reminders for upcoming tasks and deadlines.")
        );
    }
}
