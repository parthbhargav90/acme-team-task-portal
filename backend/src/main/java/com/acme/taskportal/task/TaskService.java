package com.acme.taskportal.task;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class TaskService {
 private final TaskRepository repo;
 public TaskService(TaskRepository repo){this.repo=repo;}
 public List<Task> list(TaskStatus s){return s==null?repo.findAllByOrderByCreatedAtDesc():repo.findByStatusOrderByCreatedAtDesc(s);}
 public Task get(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));}
 public Task create(TaskRequest r){Task t=new Task();apply(t,r);return repo.save(t);}
 public Task update(Long id,TaskRequest r){Task t=get(id);apply(t,r);return repo.save(t);}
 public void delete(Long id){repo.delete(get(id));}
 private void apply(Task t,TaskRequest r){t.setTitle(r.title().trim());t.setDescription(r.description());t.setStatus(r.status()==null?TaskStatus.TODO:r.status());t.setPriority(r.priority()==null?TaskPriority.MEDIUM:r.priority());t.setAssignee(r.assignee());t.setDueDate(r.dueDate());}
}
