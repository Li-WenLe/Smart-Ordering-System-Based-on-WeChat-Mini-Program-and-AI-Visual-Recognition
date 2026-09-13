package com.wxprogrem.Client;

import com.google.gson.Gson;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
@Component
public class RagFlowClient {
    @Value("${ragflow.base-url}")
    private String baseUrl;
    @Value("${ragflow.api-key}")
    private String apiKey;
    @Value("${ragflow.chat-id}")
    private String chatId;
    @Value("${ragflow.model}")
    private String model;

    private final OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    private final Gson gson = new Gson();

    public String chat(String userQuestion) throws IOException {
        String url = baseUrl + "/api/v1/openai/" + chatId + "/chat/completions";

        Map<String,Object> reqBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role","user","content", userQuestion)
                ),
                "stream", false
        );

        RequestBody body = RequestBody.create(
                gson.toJson(reqBody),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(body)
                .build();

        try(Response resp = okHttpClient.newCall(request).execute()){
            String jsonStr = resp.body().string();
            // =========打印RAGFlow原始返回，看报错信息【最重要】=========
            System.out.println("RAGFlow原始返回：" + jsonStr);
            System.out.println("http状态码：" + resp.code());

            Map<String,Object> resultMap = gson.fromJson(jsonStr, Map.class);
            List<Map<String,Object>> choices = (List) resultMap.get("choices");
            if(choices == null || choices.isEmpty()){
                throw new RuntimeException("RAGFlow接口返回异常，无choices。返回内容：" + jsonStr);
            }
            Map<String,Object> msg = (Map) choices.get(0).get("message");
            return (String) msg.get("content");
        }
    }
}
