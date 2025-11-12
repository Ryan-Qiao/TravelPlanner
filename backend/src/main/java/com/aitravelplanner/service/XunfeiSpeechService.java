package com.aitravelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 科大讯飞语音识别服务
 * 支持实时语音转文字功能
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class XunfeiSpeechService {

    @Value("${xunfei.app-id}")
    private String appId;

    @Value("${xunfei.api-key}")
    private String apiKey;

    @Value("${xunfei.api-secret}")
    private String apiSecret;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成WebSocket连接URL
     */
    public String generateWebSocketUrl() {
        try {
            String host = "iat-api.xfyun.cn";
            String path = "/v2/iat";
            String date = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH)
                    .format(new Date());

            // 构建签名字符串
            String signatureOrigin = String.format("host: %s\ndate: %s\nGET %s HTTP/1.1", host, date, path);
            
            // 计算签名
            Mac mac = Mac.getInstance("hmacsha256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "hmacsha256");
            mac.init(secretKeySpec);
            byte[] signatureBytes = mac.doFinal(signatureOrigin.getBytes(StandardCharsets.UTF_8));
            String signature = Base64.getEncoder().encodeToString(signatureBytes);

            // 构建authorization
            String authorization = String.format("api_key=\"%s\", algorithm=\"hmac-sha256\", headers=\"host date request-line\", signature=\"%s\"",
                    apiKey, signature);

            // URL编码
            String authorizationBase64 = Base64.getEncoder().encodeToString(authorization.getBytes(StandardCharsets.UTF_8));

            // 构建完整URL
            String url = String.format("wss://%s%s?authorization=%s&date=%s&host=%s",
                    host, path, authorizationBase64, 
                    java.net.URLEncoder.encode(date, StandardCharsets.UTF_8.toString()),
                    host);

            return url;
        } catch (Exception e) {
            log.error("生成WebSocket URL失败", e);
            throw new RuntimeException("语音服务初始化失败", e);
        }
    }

    /**
     * 处理语音识别结果（用于WebSocket消息处理）
     * 实际使用时，前端通过WebSocket连接进行实时语音识别
     */
    public String parseSpeechResult(String jsonResult) {
        try {
            JsonNode root = objectMapper.readTree(jsonResult);
            if (root.has("data") && root.has("code") && root.get("code").asInt() == 0) {
                JsonNode data = root.get("data");
                if (data.has("result")) {
                    JsonNode result = data.get("result");
                    if (result.has("ws")) {
                        StringBuilder text = new StringBuilder();
                        for (JsonNode ws : result.get("ws")) {
                            for (JsonNode cw : ws.get("cw")) {
                                text.append(cw.get("w").asText());
                            }
                        }
                        return text.toString();
                    }
                }
            }
            return "";
        } catch (Exception e) {
            log.error("解析语音识别结果失败", e);
            return "";
        }
    }

    /**
     * 获取语音识别配置信息（供前端使用）
     */
    public Map<String, String> getSpeechConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("appId", appId);
        config.put("webSocketUrl", generateWebSocketUrl());
        return config;
    }
}

