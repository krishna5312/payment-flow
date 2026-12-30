package com.paymentflow.payment.service;

import com.paymentflow.payment.entity.PaymentCreatedEventEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

@Service
public class PaymentCreatedEventBatchService {

    private final JdbcTemplate jdbcTemplate;

    public PaymentCreatedEventBatchService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void saveBatchIgnoreDuplicates(List<PaymentCreatedEventEntity> events) {
        String sql = """
                INSERT INTO payment_created_event 
                    (event_id, event_type, schema_version, payment_id, amount, currency, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (event_id) DO NOTHING
                """;

        jdbcTemplate.batchUpdate(sql, events, 250, (ps, event) -> {
            ps.setObject(1, event.getEventId());
            ps.setString(2, event.getEventType());
            ps.setInt(3, event.getSchemaVersion());
            ps.setObject(4, event.getPaymentId());
            ps.setBigDecimal(5, event.getAmount());
            ps.setString(6, event.getCurrency());
            ps.setTimestamp(7, Timestamp.from(event.getCreatedAt()));
        });
    }
}
