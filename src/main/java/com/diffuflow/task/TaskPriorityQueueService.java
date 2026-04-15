package com.diffuflow.task;

import com.diffuflow.config.DiffuFlowProperties;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

/**
 * Redis ZSet 优先级队列：VIP 分数更小，{@link org.springframework.data.redis.core.ZSetOperations#popMin} 先出队。
 */
@Service
public class TaskPriorityQueueService {

    private static final double VIP_OFFSET = 0;
    private static final double NORMAL_OFFSET = 1e15;
    private static final AtomicLong SEQ = new AtomicLong();

    private final StringRedisTemplate redis;
    private final DiffuFlowProperties props;

    public TaskPriorityQueueService(StringRedisTemplate redis, DiffuFlowProperties props) {
        this.redis = redis;
        this.props = props;
    }

    public void enqueue(String taskId, boolean vip) {
        double score = (vip ? VIP_OFFSET : NORMAL_OFFSET) + SEQ.incrementAndGet();
        redis.opsForZSet().add(props.getQueue().getZsetKey(), taskId, score);
    }

    public Optional<String> dequeue() {
        String key = props.getQueue().getZsetKey();
        ZSetOperations.TypedTuple<String> popped = redis.opsForZSet().popMin(key);
        if (popped == null || popped.getValue() == null) {
            return Optional.empty();
        }
        return Optional.of(popped.getValue());
    }
}
