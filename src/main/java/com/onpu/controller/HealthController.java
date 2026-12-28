package com.onpu.controller;

import com.onpu.service.HealthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 外から API と DB が生きているかを確かめるための口。認証なしで呼べるので、状態以外は返さない */
@RestController
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, String>> health() {
        try {
            healthService.checkDatabase();
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (DataAccessException | org.jooq.exception.DataAccessException e) {
            // 接続できないときは、Spring の例外に変換されず jOOQ の例外のまま飛んでくる
            log.warn("ヘルスチェックで DB に届きませんでした", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("status", "error"));
        }
    }
}
