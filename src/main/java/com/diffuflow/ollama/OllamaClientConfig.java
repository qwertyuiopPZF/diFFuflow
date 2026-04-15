package com.diffuflow.ollama;

import com.diffuflow.config.DiffuFlowProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

@Configuration
public class OllamaClientConfig {

    @Bean
    public OllamaApi ollamaApi(DiffuFlowProperties props, ObjectMapper mapper) {
        OkHttpClient http =
                new OkHttpClient.Builder().readTimeout(120, TimeUnit.SECONDS).build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(normalizeBase(props.getOllama().getBaseUrl()))
                .client(http)
                .addConverterFactory(JacksonConverterFactory.create(mapper))
                .build();
        return retrofit.create(OllamaApi.class);
    }

    private static String normalizeBase(String url) {
        if (url.endsWith("/")) {
            return url;
        }
        return url + "/";
    }
}
