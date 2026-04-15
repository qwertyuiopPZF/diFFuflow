package com.diffuflow.comfy;

import com.diffuflow.config.DiffuFlowProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * ComfyUI HTTP 提交占位：可在此扩展 Retrofit 调用 /prompt、轮询历史等。
 */
@Component
public class ComfyUiClient {

    private static final Logger log = LoggerFactory.getLogger(ComfyUiClient.class);

    private final DiffuFlowProperties props;

    public ComfyUiClient(DiffuFlowProperties props) {
        this.props = props;
    }

    public String submitWorkflow(String promptEn) {
        log.info("ComfyUI stub submit, baseUrl={}, promptLen={}", props.getComfy().getBaseUrl(), promptEn.length());
        return "mock-prompt-id";
    }
}
