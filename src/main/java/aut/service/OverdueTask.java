package aut.service;

import java.time.LocalDate;

public record OverdueTask(long id, String title, LocalDate dueDate, String listName) {
}
