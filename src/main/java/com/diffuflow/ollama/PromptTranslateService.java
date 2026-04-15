package com.diffuflow.ollama;

import com.diffuflow.config.DiffuFlowProperties;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import retrofit2.Response;

@Service
public class PromptTranslateService {

    private static final Logger log = LoggerFactory.getLogger(PromptTranslateService.class);

    private final OllamaApi ollamaApi;
    private final DiffuFlowProperties props;

    public PromptTranslateService(OllamaApi ollamaApi, DiffuFlowProperties props) {
        this.ollamaApi = ollamaApi;
        this.props = props;
    }

    /**
     * 调用 Ollama Chat，将中文提示词翻译为英文 Stable Diffusion 提示词。
     * 服务不可用时回退为原文，避免阻塞队列。
     */
    public String translateZhToEn(String zh) {
        OllamaChatRequest req = new OllamaChatRequest();
        req.setModel(props.getOllama().getTranslateModel());
        req.setStream(false);
        req.setMessages(
                List.of(
                        new OllamaChatMessage(
                                "system",
                                "You translate Chinese image prompts into concise English SD prompts. "
                                        + "Reply with English only, comma-separated keywords, no quotes."),
                        new OllamaChatMessage("user", zh)));

        try {
            Response<OllamaChatResponse> resp = ollamaApi.chat(req).execute();
            if (!resp.isSuccessful() || resp.body() == null || resp.body().getMessage() == null) {
                log.warn("Ollama translate failed: {}", resp.code());
                return zh;
            }
            String en = resp.body().getMessage().getContent();
            return en == null || en.isBlank() ? zh : en.trim();
        } catch (IOException e) {
            log.warn("Ollama translate error: {}", e.toString());
            return zh;
        }
    }
}
