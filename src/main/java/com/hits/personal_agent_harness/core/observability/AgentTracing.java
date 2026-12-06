package com.hits.personal_agent_harness.core.observability;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.stereotype.Component;

@Component
public class AgentTracing {
    private final ObservationRegistry registry;

    public AgentTracing(ObservationRegistry registry) {
        this.registry = registry;
    }

    public Observation start(String name) {
        return Observation.createNotStarted(name, registry).start();
    }
}
