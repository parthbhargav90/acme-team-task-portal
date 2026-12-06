package com.acme.taskportal.task;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TaskEnumTest {
 @Test void workflowHasThreeStates(){assertEquals(3,TaskStatus.values().length);}
 @Test void urgentPriorityExists(){assertEquals(TaskPriority.URGENT,TaskPriority.valueOf("URGENT"));}
}
