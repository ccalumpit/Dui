/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.FactoryMethod;

import com.mycompany.nihao_labact1.Data.Objects.Task;
import java.time.LocalDateTime;

/**
 *
 * @author pc1
 */
public class RecurringTask extends Task {
    private String frequency; // "Daily", "Weekly", "Monthly"
    private LocalDateTime nextOccurrence; // When this task should appear next
    private LocalDateTime lastCompleted; // Track when it was last completed

    public RecurringTask(Task base, String frequency) {
        super(base.getId(), base.getUserId(), base.getTitle(), base.getNotes(),
                base.getCreatedAt(), base.getDeadline(), base.getFolderId(),
                base.getFolderName(), base.isReminderSent());
        this.frequency = frequency;
        this.nextOccurrence = calculateNextOccurrence(LocalDateTime.now());
        this.lastCompleted = null;
        setType("Recurring");
        setExtraInfo(frequency);
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
        setExtraInfo(frequency);
    }

    public LocalDateTime getNextOccurrence() {
        return nextOccurrence;
    }

    public void setNextOccurrence(LocalDateTime nextOccurrence) {
        this.nextOccurrence = nextOccurrence;
    }

    public LocalDateTime getLastCompleted() {
        return lastCompleted;
    }

    public void setLastCompleted(LocalDateTime lastCompleted) {
        this.lastCompleted = lastCompleted;
    }

    /**
     * Calculate the next occurrence based on frequency
     */
    public LocalDateTime calculateNextOccurrence(LocalDateTime from) {
        switch (frequency) {
            case "Daily":
                return from.plusDays(1);
            case "Weekly":
                return from.plusWeeks(1);
            case "Monthly":
                return from.plusMonths(1);
            default:
                return from.plusDays(1);
        }
    }

    /**
     * Check if this recurring task should be visible today
     */
    public boolean shouldShowToday() {
        LocalDateTime now = LocalDateTime.now();
        return nextOccurrence != null
                && (nextOccurrence.isBefore(now) || nextOccurrence.toLocalDate().equals(now.toLocalDate()));
    }

    /**
     * Mark task as completed and schedule next occurrence
     */
    public void markCompletedAndReschedule() {
        this.lastCompleted = LocalDateTime.now();
        this.nextOccurrence = calculateNextOccurrence(lastCompleted);
        // Reset completion status for the next occurrence
        setCompleted(false);
    }
}

