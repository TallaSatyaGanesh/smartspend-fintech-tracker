package com.fintech.smartspend.controller;

import com.fintech.smartspend.dto.AlertConfigDto;
import com.fintech.smartspend.model.AlertLog;
import com.fintech.smartspend.service.alert.AlertConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertController {

    private final AlertConfigService alertConfigService;

    public AlertController(AlertConfigService alertConfigService) {
        this.alertConfigService = alertConfigService;
    }

    @GetMapping("/config")
    public AlertConfigDto getAlertConfig() {
        return alertConfigService.getConfigDto();
    }

    @PutMapping("/config")
    public AlertConfigDto updateAlertConfig(@RequestBody AlertConfigDto dto) {
        return alertConfigService.updateConfig(dto);
    }

    @GetMapping("/logs")
    public List<AlertLog> getAlertLogs() {
        return alertConfigService.getRecentLogs();
    }

    @PostMapping("/test")
    public List<AlertLog> sendTestAlert() {
        return alertConfigService.sendTestAlert();
    }
}
