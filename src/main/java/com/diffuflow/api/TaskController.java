package com.diffuflow.api;

import com.diffuflow.api.dto.CreateTaskRequest;
import com.diffuflow.api.dto.TaskResponse;
import com.diffuflow.context.UserContext;
import com.diffuflow.task.GenerationTask;
import com.diffuflow.task.GenerationTaskRepository;
import com.diffuflow.task.TaskSubmissionService;
import jakarta.validation.Valid;
import java.util.HashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskSubmissionService submissionService;
    private final GenerationTaskRepository taskRepo;

    public TaskController(TaskSubmissionService submissionService, GenerationTaskRepository taskRepo) {
        this.submissionService = submissionService;
        this.taskRepo = taskRepo;
    }

    @PostMapping
    public TaskResponse create(@Valid @RequestBody CreateTaskRequest req) {
        UserContext ctx = new UserContext();
        ctx.setUserId(req.getUserId());
        ctx.setDisplayName(req.getDisplayName());
        ctx.setVip(req.isVip());
        ctx.setExtra(new HashMap<>());
        GenerationTask t = submissionService.submit(req.getUserId(), req.getPromptZh(), req.isVip(), req.getCostCents(), ctx);
        return TaskResponse.from(t);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(@PathVariable String id) {
        return taskRepo.findById(id).map(t -> ResponseEntity.ok(TaskResponse.from(t))).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
