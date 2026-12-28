package com.smartcommunity.common.event;

/**
 * RabbitMQ 领域事件拓扑常量：topic 交换机 + 按消费方划分的队列 + 死信队列。
 * <p>路由键直接使用事件类型（{@link EventTypes}），队列绑定在业务服务侧声明。</p>
 */
public final class EventTopology {

    /** 领域事件主交换机（topic） */
    public static final String EXCHANGE = "sc.domain-event";
    /** 死信交换机 */
    public static final String DLX_EXCHANGE = "sc.domain-event.dlx";

    /** 消息通知服务消费队列 */
    public static final String MESSAGE_QUEUE = "sc.message.event.queue";
    public static final String MESSAGE_DLQ = "sc.message.event.dlq";

    /** 统计服务消费队列 */
    public static final String STATISTICS_QUEUE = "sc.statistics.event.queue";
    public static final String STATISTICS_DLQ = "sc.statistics.event.dlq";

    private EventTopology() {
    }

    /** 事件类型与路由键一一对应，便于按事件类型做死信排查 */
    public static String routingKey(String eventType) {
        return eventType;
    }
}
