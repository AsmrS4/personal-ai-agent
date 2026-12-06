package com.hits.personal_agent_harness.core.conversation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CurrentUserService {
    private final UUID demoUserId;

    public CurrentUserService(@Value("${user.user-id}") UUID demoUserId) {
        this.demoUserId = demoUserId;
    }

    public UUID currentUserId() { return demoUserId; }
}
