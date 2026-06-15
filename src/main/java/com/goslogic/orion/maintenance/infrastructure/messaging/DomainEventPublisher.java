package com.goslogic.orion.maintenance.infrastructure.messaging;

import java.util.Map;

public interface DomainEventPublisher {

    void publish(String topic, Map<String, Object> payload);
}
