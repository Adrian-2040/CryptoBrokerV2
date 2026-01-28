package com.example.cryptobroker.controller;

import org.camunda.bpm.engine.RuntimeService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API do uruchamiania procesów BPMN
 */
@RestController
@RequestMapping("/api/process")
public class ProcessController {

    private final RuntimeService runtimeService;

    public ProcessController(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    /**
     * Start procesu CryptoBroker (prosty)
     * GET/POST http://localhost:8080/api/process/start?akcja=KUP&userId=user123
     */
    @RequestMapping(value = "/start", method = {RequestMethod.GET, RequestMethod.POST})
    public String startProcess(
            @RequestParam String akcja,
            @RequestParam(defaultValue = "user123") String userId) {

        Map<String, Object> variables = new HashMap<>();
        variables.put("akcja", akcja);
        variables.put("userId", userId);
        variables.put("kwota", 0.5); // 0.5 BTC
        variables.put("saldo", 100000.0); // $100,000
        variables.put("krypto", 2.0); // 2 BTC
        variables.put("kryptoSymbol", "BTC");
        variables.put("userLevel", "ADVANCED");

        runtimeService.startProcessInstanceByKey(
                "cryptoMainProcess",
                variables
        );

        return "✅ Proces CryptoBroker uruchomiony z akcją: " + akcja + " dla usera: " + userId;
    }

    /**
     * Start procesu CryptoBroker (zaawansowany z parametrami)
     * POST http://localhost:8080/api/process/start-advanced
     * Body: {
     *   "akcja": "KUP",
     *   "userId": "user123",
     *   "kwota": 1.5,
     *   "saldo": 100000,
     *   "krypto": 5.0,
     *   "userLevel": "EXPERT"
     * }
     */
    @PostMapping("/start-advanced")
    public Map<String, Object> startProcessAdvanced(@RequestBody Map<String, Object> request) {

        Map<String, Object> variables = new HashMap<>();
        variables.put("akcja", request.getOrDefault("akcja", "KUP"));
        variables.put("userId", request.getOrDefault("userId", "user123"));
        variables.put("kwota", request.getOrDefault("kwota", 1.0));
        variables.put("saldo", request.getOrDefault("saldo", 100000.0));
        variables.put("krypto", request.getOrDefault("krypto", 2.0));
        variables.put("kryptoSymbol", request.getOrDefault("kryptoSymbol", "BTC"));
        variables.put("userLevel", request.getOrDefault("userLevel", "ADVANCED"));

        String processInstanceId = runtimeService.startProcessInstanceByKey(
                "cryptoMainProcess",
                variables
        ).getId();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("message", "Proces uruchomiony");
        response.put("processInstanceId", processInstanceId);
        response.put("variables", variables);

        return response;
    }

    /**
     * Sprawdź status procesu
     * GET http://localhost:8080/api/process/status/{processInstanceId}
     */
    @GetMapping("/status/{processInstanceId}")
    public Map<String, Object> getProcessStatus(@PathVariable String processInstanceId) {
        Map<String, Object> response = new HashMap<>();

        try {
            boolean isActive = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .active()
                    .count() > 0;

            response.put("processInstanceId", processInstanceId);
            response.put("isActive", isActive);
            response.put("status", isActive ? "RUNNING" : "COMPLETED");

        } catch (Exception e) {
            response.put("error", e.getMessage());
            response.put("status", "ERROR");
        }

        return response;
    }
}