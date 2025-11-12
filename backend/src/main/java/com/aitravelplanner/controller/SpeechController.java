package com.aitravelplanner.controller;

import com.aitravelplanner.service.XunfeiSpeechService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/speech")
@RequiredArgsConstructor
@CrossOrigin
public class SpeechController {

    private final XunfeiSpeechService speechService;

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getSpeechConfig() {
        return ResponseEntity.ok(speechService.getSpeechConfig());
    }

    @PostMapping("/parse")
    public ResponseEntity<Map<String, String>> parseSpeechResult(@RequestBody Map<String, String> request) {
        String result = speechService.parseSpeechResult(request.get("result"));
        return ResponseEntity.ok(Map.of("text", result));
    }
}

