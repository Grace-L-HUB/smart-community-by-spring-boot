package com.smartcommunity.common.event;

import java.time.Instant;
import java.util.UUID;

/**
 * 领域事件统一信封，作为微服务之间的异步契约。
 * <pre>
 * {
 *   "eventId": "uuid",
 *   "eventType": "PAYMENT_COMPLETED",
 *   "occurredAt": "2027-03-01T10:00:00Z",
 *   "version": "1.0",
 *   "payload": { ... }
 * }
 * </pre>
 * 消费端按 {@code eventId} 去重以保证幂等。
 *
 * @param eventId    事件唯一标识，消费幂等去重键
 * @param eventType  事件类型，见 {@link EventTypes}
 * @param occurredAt 事件发生时间，用于计算消息触达延迟
 * @param version    事件契约版本
 * @param payload    业务载荷
 */
public record DomainEvent<T>(String eventId, String eventType, Instant occurredAt, String version, T payload) {

    public static final String CURRENT_VERSION = "1.0";

    public static <T> DomainEvent<T> of(String eventType, T payload) {
        return new DomainEvent<>(UUID.randomUUID().toString(), eventType, Instant.now(), CURRENT_VERSION, payload);
    }
}
