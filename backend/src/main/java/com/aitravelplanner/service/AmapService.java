package com.aitravelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 高德地图服务
 * 提供地理位置服务、POI搜索、路径规划等功能
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AmapService {

    @Value("${amap.key}")
    private String apiKey;

    @Value("${amap.base-url}")
    private String baseUrl;

    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 地理编码：将地址转换为经纬度
     */
    public Map<String, Double> geocode(String address) {
        try {
            String url = baseUrl + "/geocode/geo?key=" + apiKey + "&address=" + 
                        java.net.URLEncoder.encode(address, "UTF-8");
            
            Request request = new Request.Builder().url(url).build();
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String body = response.body().string();
                    JsonNode root = objectMapper.readTree(body);
                    
                    if (root.has("status") && root.get("status").asText().equals("1")) {
                        JsonNode geocodes = root.get("geocodes");
                        if (geocodes.isArray() && geocodes.size() > 0) {
                            String location = geocodes.get(0).get("location").asText();
                            String[] coords = location.split(",");
                            
                            Map<String, Double> result = new HashMap<>();
                            result.put("longitude", Double.parseDouble(coords[0]));
                            result.put("latitude", Double.parseDouble(coords[1]));
                            return result;
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("地理编码失败: " + address, e);
        }
        return null;
    }

    /**
     * 逆地理编码：将经纬度转换为地址
     */
    public String reverseGeocode(double longitude, double latitude) {
        try {
            String url = baseUrl + "/geocode/regeo?key=" + apiKey + 
                        "&location=" + longitude + "," + latitude;
            
            Request request = new Request.Builder().url(url).build();
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String body = response.body().string();
                    JsonNode root = objectMapper.readTree(body);
                    
                    if (root.has("status") && root.get("status").asText().equals("1")) {
                        JsonNode regeocode = root.get("regeocode");
                        if (regeocode.has("formatted_address")) {
                            return regeocode.get("formatted_address").asText();
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("逆地理编码失败", e);
        }
        return null;
    }

    /**
     * POI搜索：搜索兴趣点（景点、餐厅、酒店等）
     */
    public List<Map<String, Object>> searchPOI(String keywords, String city, String types) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            String url = baseUrl + "/place/text?key=" + apiKey + 
                        "&keywords=" + java.net.URLEncoder.encode(keywords, "UTF-8") +
                        "&city=" + (city != null ? java.net.URLEncoder.encode(city, "UTF-8") : "") +
                        (types != null ? "&types=" + types : "");
            
            Request request = new Request.Builder().url(url).build();
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String body = response.body().string();
                    JsonNode root = objectMapper.readTree(body);
                    
                    if (root.has("status") && root.get("status").asText().equals("1")) {
                        JsonNode pois = root.get("pois");
                        if (pois.isArray()) {
                            for (JsonNode poi : pois) {
                                Map<String, Object> poiData = new HashMap<>();
                                poiData.put("name", poi.has("name") ? poi.get("name").asText() : "");
                                poiData.put("address", poi.has("address") ? poi.get("address").asText() : "");
                                poiData.put("location", poi.has("location") ? poi.get("location").asText() : "");
                                poiData.put("type", poi.has("type") ? poi.get("type").asText() : "");
                                poiData.put("tel", poi.has("tel") ? poi.get("tel").asText() : "");
                                
                                if (poi.has("location")) {
                                    String location = poi.get("location").asText();
                                    String[] coords = location.split(",");
                                    if (coords.length == 2) {
                                        Map<String, Double> coord = new HashMap<>();
                                        coord.put("longitude", Double.parseDouble(coords[0]));
                                        coord.put("latitude", Double.parseDouble(coords[1]));
                                        poiData.put("coordinates", coord);
                                    }
                                }
                                
                                results.add(poiData);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("POI搜索失败", e);
        }
        
        return results;
    }

    /**
     * 路径规划：计算两点之间的路线
     */
    public Map<String, Object> routePlanning(double originLng, double originLat,
                                             double destLng, double destLat,
                                             String strategy) {
        // strategy: 0-速度优先, 1-费用优先, 2-距离优先, 3-不走高速
        try {
            String url = baseUrl + "/direction/driving?key=" + apiKey +
                        "&origin=" + originLng + "," + originLat +
                        "&destination=" + destLng + "," + destLat +
                        "&strategy=" + (strategy != null ? strategy : "0");
            
            Request request = new Request.Builder().url(url).build();
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String body = response.body().string();
                    JsonNode root = objectMapper.readTree(body);
                    
                    if (root.has("status") && root.get("status").asText().equals("1")) {
                        JsonNode route = root.get("route");
                        Map<String, Object> result = new HashMap<>();
                        
                        if (route.has("paths") && route.get("paths").isArray() && 
                            route.get("paths").size() > 0) {
                            JsonNode path = route.get("paths").get(0);
                            
                            result.put("distance", path.has("distance") ? 
                                      path.get("distance").asDouble() / 1000 : 0); // 转换为公里
                            result.put("duration", path.has("duration") ? 
                                      path.get("duration").asDouble() / 60 : 0); // 转换为分钟
                            result.put("tolls", path.has("tolls") ? 
                                      path.get("tolls").asDouble() : 0);
                            result.put("tollDistance", path.has("toll_distance") ? 
                                      path.get("toll_distance").asDouble() / 1000 : 0);
                            
                            if (path.has("steps")) {
                                List<Map<String, Object>> steps = new ArrayList<>();
                                for (JsonNode step : path.get("steps")) {
                                    Map<String, Object> stepData = new HashMap<>();
                                    stepData.put("instruction", step.has("instruction") ? 
                                                step.get("instruction").asText() : "");
                                    stepData.put("road", step.has("road") ? 
                                                step.get("road").asText() : "");
                                    stepData.put("distance", step.has("distance") ? 
                                                step.get("distance").asDouble() / 1000 : 0);
                                    steps.add(stepData);
                                }
                                result.put("steps", steps);
                            }
                        }
                        
                        return result;
                    }
                }
            }
        } catch (Exception e) {
            log.error("路径规划失败", e);
        }
        return null;
    }

    /**
     * 获取地图配置（供前端使用）
     */
    public Map<String, String> getMapConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("apiKey", apiKey);
        config.put("baseUrl", baseUrl);
        return config;
    }
}

