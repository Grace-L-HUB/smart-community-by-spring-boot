package com.smartcommunity.common.event;

/**
 * 领域事件类型常量，同时作为 RabbitMQ 路由键。
 */
public final class EventTypes {

    /** 缴费完成：property 发布，message / statistics 消费 */
    public static final String PAYMENT_COMPLETED = "PAYMENT_COMPLETED";
    /** 工单派发：property 发布，message / statistics 消费 */
    public static final String WORK_ORDER_DISPATCHED = "WORK_ORDER_DISPATCHED";
    /** 工单完成：property 发布，message / statistics 消费 */
    public static final String WORK_ORDER_COMPLETED = "WORK_ORDER_COMPLETED";
    /** 告警触发：security 发布，message / statistics 消费 */
    public static final String ALARM_TRIGGERED = "ALARM_TRIGGERED";
    /** 告警状态变更：security 发布，message / statistics 消费 */
    public static final String ALARM_STATUS_CHANGED = "ALARM_STATUS_CHANGED";
    /** 公告发布：property 发布，message 消费 */
    public static final String ANNOUNCEMENT_PUBLISHED = "ANNOUNCEMENT_PUBLISHED";
    /** 消息已消费：message 发布，statistics 消费，用于聚合消息触达延迟 */
    public static final String MESSAGE_CONSUMED = "MESSAGE_CONSUMED";

    private EventTypes() {
    }
}
