package com.aitravelplanner.controller;

import com.aitravelplanner.service.AmapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
@CrossOrigin
public class MapController {

    private final AmapService amapService;

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getMapConfig() {
        return ResponseEntity.ok(amapService.getMapConfig());
    }

    @GetMapping("/geocode")
    public ResponseEntity<Map<String, Double>> geocode(@RequestParam String address) {
        Map<String, Double> result = amapService.geocode(address);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }

    @GetMapping("/reverse-geocode")
    public ResponseEntity<Map<String, String>> reverseGeocode(
            @RequestParam double longitude,
            @RequestParam double latitude) {
        String address = amapService.reverseGeocode(longitude, latitude);
        return address != null ? 
            ResponseEntity.ok(Map.of("address", address)) : 
            ResponseEntity.notFound().build();
    }

    @GetMapping("/poi")
    public ResponseEntity<List<Map<String, Object>>> searchPOI(
            @RequestParam String keywords,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String types) {
        return ResponseEntity.ok(amapService.searchPOI(keywords, city, types));
    }

    @GetMapping("/route")
    public ResponseEntity<Map<String, Object>> routePlanning(
            @RequestParam double originLng,
            @RequestParam double originLat,
            @RequestParam double destLng,
            @RequestParam double destLat,
            @RequestParam(required = false, defaultValue = "0") String strategy) {
        Map<String, Object> result = amapService.routePlanning(
            originLng, originLat, destLng, destLat, strategy);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }
}

