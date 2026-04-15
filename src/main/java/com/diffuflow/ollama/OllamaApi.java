package com.diffuflow.ollama;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OllamaApi {

    @POST("/api/chat")
    Call<OllamaChatResponse> chat(@Body OllamaChatRequest request);
}
