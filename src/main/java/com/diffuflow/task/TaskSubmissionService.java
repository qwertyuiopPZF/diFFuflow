package com.diffuflow.task;

import com.diffuflow.config.DiffuFlowProperties;
import com.diffuflow.context.UserContext;
import com.diffuflow.context.UserContextRedisStore;
import com.diffuflow.wallet.WalletService;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskSubmissionService {

    private final GenerationTaskRepository taskRepo;
    private final TaskPriorityQueueService queue;
    private final UserContextRedisStore contextStore;
    private final WalletService walletService;
    private final DiffuFlowProperties props;

    public TaskSubmissionService(
            GenerationTaskRepository taskRepo,
            TaskPriorityQueueService queue,
            UserContextRedisStore contextStore,
            WalletService walletService,
            DiffuFlowProperties props) {
        this.taskRepo = taskRepo;
        this.queue = queue;
        this.contextStore = contextStore;
        this.walletService = walletService;
        this.props = props;
    }

    @Transactional
    public GenerationTask submit(String userId, String promptZh, boolean vip, long costCents, UserContext ctx) {
        walletService.ensureAccount(userId, props.getWallet().getDefaultBalanceCents());
        String id = UUID.randomUUID().toString().replace("-", "").substring(0, 24);
        walletService.preFreeze(userId, costCents, id);

        GenerationTask t = new GenerationTask();
        t.setId(id);
        t.setUserId(userId);
        t.setPromptZh(promptZh);
        t.setVip(vip);
        t.setCostCents(costCents);
        t.setStatus(TaskStatus.PENDING);
        t.setCreatedAt(Instant.now());
        t.setUpdatedAt(Instant.now());
        taskRepo.save(t);

        ctx.setUserId(userId);
        ctx.setVip(vip);
        contextStore.save(id, ctx);

        queue.enqueue(id, vip);
        return t;
    }
}
