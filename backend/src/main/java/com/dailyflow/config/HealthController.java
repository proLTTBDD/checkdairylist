package com.dailyflow.config;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API kiem tra suc khoe he thong.
 * Dung de xac nhan Backend va MySQL hoat dong truoc khi trien khai cac module khac.
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * GET /api/v1/health
     * Ket qua mong doi: {"status":"UP","application":"DailyFlow","database":"CONNECTED"}
     */
    @GetMapping
    public Map<String, Object> health() {
        String dbStatus;
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            dbStatus = (result != null && result == 1) ? "CONNECTED" : "ERROR";
        } catch (Exception e) {
            dbStatus = "ERROR: " + e.getMessage();
        }
        return Map.of(
            "status", "UP",
            "application", "DailyFlow",
            "database", dbStatus
        );
    }
}
