package com.hits.personal_agent_harness.core.observability;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgentTracing {
    private final ObservationRegistry registry;
    public Observation start(String name) {
        return Observation.createNotStarted(name, registry).start();
    }
}
