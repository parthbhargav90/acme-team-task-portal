package com.acme.taskportal.task;
import jakarta.validation.constraints.*;
import java.time.Instant;
public record TaskRequest(@NotBlank @Size(max=140) String title,@Size(max=2000) String description,TaskStatus status,TaskPriority priority,@Size(max=120) String assignee,Instant dueDate) {}
