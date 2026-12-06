package com.acme.taskportal.task;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="tasks")
public class Task {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=140) private String title;
 @Column(length=2000) private String description;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private TaskStatus status=TaskStatus.TODO;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private TaskPriority priority=TaskPriority.MEDIUM;
 @Column(length=120) private String assignee;
 private Instant dueDate;
 @Column(nullable=false,updatable=false) private Instant createdAt;
 @Column(nullable=false) private Instant updatedAt;
 @PrePersist void create(){createdAt=Instant.now();updatedAt=createdAt;}
 @PreUpdate void update(){updatedAt=Instant.now();}
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public TaskStatus getStatus(){return status;} public void setStatus(TaskStatus v){status=v;}
 public TaskPriority getPriority(){return priority;} public void setPriority(TaskPriority v){priority=v;}
 public String getAssignee(){return assignee;} public void setAssignee(String v){assignee=v;}
 public Instant getDueDate(){return dueDate;} public void setDueDate(Instant v){dueDate=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
