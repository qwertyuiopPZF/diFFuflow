package com.diffuflow.infra;

import com.diffuflow.config.DiffuFlowProperties;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

/**
 * 分布式信号量限制 GPU 并发，防止下游 ComfyUI/推理实例过载。
 */
@Component
public class GpuSemaphoreBootstrap {

    private final RedissonClient redisson;
    private final DiffuFlowProperties props;

    public GpuSemaphoreBootstrap(RedissonClient redisson, DiffuFlowProperties props) {
        this.redisson = redisson;
        this.props = props;
    }

    @PostConstruct
    public void initPermits() {
        RSemaphore sem = redisson.getSemaphore(props.getGpu().getSemaphoreName());
        sem.trySetPermits(props.getGpu().getMaxConcurrent());
    }
}
