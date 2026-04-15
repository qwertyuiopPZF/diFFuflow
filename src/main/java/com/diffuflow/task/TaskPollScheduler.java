package com.diffuflow.task;

import com.diffuflow.comfy.ComfyUiClient;
import com.diffuflow.config.DiffuFlowProperties;
import com.diffuflow.context.UserContextRedisStore;
import com.diffuflow.notify.ProgressNotifier;
import com.diffuflow.ollama.PromptTranslateService;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.redisson.api.RLock;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时异步拉取队列（削峰），结合 Redisson 分布式锁防多实例重复执行同一任务，信号量限制 GPU 并发。
 */
@Component
public class TaskPollScheduler {

    private static final Logger log = LoggerFactory.getLogger(TaskPollScheduler.class);

    private final TaskPriorityQueueService queue;
    private final GenerationTaskRepository taskRepo;
    private final TaskStateService taskStateService;
    private final RedissonClient redisson;
    private final DiffuFlowProperties props;
    private final PromptTranslateService translateService;
    private final ComfyUiClient comfyUiClient;
    private final ProgressNotifier notifier;
    private final UserContextRedisStore contextStore;

    public TaskPollScheduler(
            TaskPriorityQueueService queue,
            GenerationTaskRepository taskRepo,
            TaskStateService taskStateService,
            RedissonClient redisson,
            DiffuFlowProperties props,
            PromptTranslateService translateService,
            ComfyUiClient comfyUiClient,
            ProgressNotifier notifier,
            UserContextRedisStore contextStore) {
        this.queue = queue;
        this.taskRepo = taskRepo;
        this.taskStateService = taskStateService;
        this.redisson = redisson;
        this.props = props;
        this.translateService = translateService;
        this.comfyUiClient = comfyUiClient;
        this.notifier = notifier;
        this.contextStore = contextStore;
    }

    @Scheduled(fixedDelayString = "${diffuflow.poll-ms:500}")
    public void pollOnce() {
        Optional<String> taskIdOpt = queue.dequeue();
        if (taskIdOpt.isEmpty()) {
            return;
        }
        String taskId = taskIdOpt.get();
        GenerationTask task = taskRepo.findById(taskId).orElse(null);
        if (task == null) {
            return;
        }
        boolean vip = task.isVip();

        RLock lock = redisson.getLock("diffuflow:task-exec:" + taskId);
        boolean locked = false;
        try {
            locked = lock.tryLock(2, 300, TimeUnit.SECONDS);
            if (!locked) {
                queue.enqueue(taskId, vip);
                return;
            }

            RSemaphore gpu = redisson.getSemaphore(props.getGpu().getSemaphoreName());
            boolean acquired = gpu.tryAcquire(120, TimeUnit.SECONDS);
            if (!acquired) {
                queue.enqueue(taskId, vip);
                return;
            }
            try {
                processTask(task);
            } finally {
                gpu.release();
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            queue.enqueue(taskId, vip);
        } catch (Exception ex) {
            log.error("task failed {}", taskId, ex);
            taskStateService.fail(taskId, ex.getMessage() != null ? ex.getMessage() : "error");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void processTask(GenerationTask task) throws InterruptedException {
        taskStateService.markRunning(task.getId());
        notifier.publish(
                task.getUserId(),
                Map.of("taskId", task.getId(), "phase", "RUNNING", "progress", 5, "message", "started"));

        contextStore
                .load(task.getId())
                .ifPresent(ctx -> log.info("restored UserContext userId={}, vip={}", ctx.getUserId(), ctx.isVip()));

        String en = translateService.translateZhToEn(task.getPromptZh());
        taskStateService.updatePromptEn(task.getId(), en);
        notifier.publish(
                task.getUserId(),
                Map.of("taskId", task.getId(), "phase", "TRANSLATED", "progress", 20, "promptEn", en));

        comfyUiClient.submitWorkflow(en);
        for (int p : new int[] {40, 70, 100}) {
            TimeUnit.MILLISECONDS.sleep(400);
            notifier.publish(
                    task.getUserId(),
                    Map.of("taskId", task.getId(), "phase", "GENERATING", "progress", p));
        }

        taskStateService.completeSuccess(task.getId());
        notifier.publish(
                task.getUserId(),
                Map.of("taskId", task.getId(), "phase", "DONE", "progress", 100, "imageUrl", "/mock/result.png"));
    }
}
