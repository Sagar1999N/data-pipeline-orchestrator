package com.ecommerce.orchestrator.repository;

import java.sql.ResultSet;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.ecommerce.orchestrator.model.ProcessingLog;

@Repository
public class ProcessingLogRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String CREATE_TABLE =
        "CREATE TABLE IF NOT EXISTS processing_log (" +
        "processing_date TEXT PRIMARY KEY, " +
        "status TEXT NOT NULL, " +
        "retries INTEGER DEFAULT 0, " +
        "start_time TEXT, " +
        "end_time TEXT, " +
        "bronze_count INTEGER, " +
        "silver_count INTEGER, " +
        "gold_count INTEGER, " +
        "error_message TEXT" +
        ")";

    public void createTableIfNotExists() {
        jdbcTemplate.execute(CREATE_TABLE);
    }

    public void saveOrUpdate(ProcessingLog log) {
        String sql = """
            INSERT INTO processing_log (
                processing_date, status, retries, start_time, end_time,
                bronze_count, silver_count, gold_count, error_message
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(processing_date) DO UPDATE SET
                status=excluded.status,
                retries=excluded.retries,
                start_time=excluded.start_time,
                end_time=excluded.end_time,
                bronze_count=excluded.bronze_count,
                silver_count=excluded.silver_count,
                gold_count=excluded.gold_count,
                error_message=excluded.error_message
            """;
        jdbcTemplate.update(sql,
            log.getProcessingDate(),
            log.getStatus(),
            log.getRetries(),
            log.getStartTime(),
            log.getEndTime(),
            log.getBronzeCount(),
            log.getSilverCount(),
            log.getGoldCount(),
            log.getErrorMessage()
        );
    }

    public ProcessingLog findByDate(String date) {
        try {
            return jdbcTemplate.queryForObject(
                "SELECT * FROM processing_log WHERE processing_date = ?",
                rowMapper(), date);
        } catch (Exception e) {
            return null;
        }
    }

    private RowMapper<ProcessingLog> rowMapper() {
        return (ResultSet rs, int rowNum) -> {
            ProcessingLog log = new ProcessingLog();
            log.setProcessingDate(rs.getString("processing_date"));
            log.setStatus(rs.getString("status"));
            log.setRetries(rs.getInt("retries"));
            log.setStartTime(rs.getString("start_time") != null ? 
                Instant.parse(rs.getString("start_time")) : null);
            log.setEndTime(rs.getString("end_time") != null ? 
                Instant.parse(rs.getString("end_time")) : null);
            log.setBronzeCount(rs.getLong("bronze_count"));
            log.setSilverCount(rs.getLong("silver_count"));
            log.setGoldCount(rs.getLong("gold_count"));
            log.setErrorMessage(rs.getString("error_message"));
            return log;
        };
    }
}