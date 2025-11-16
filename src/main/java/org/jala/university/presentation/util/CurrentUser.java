package org.jala.university.presentation.util;

import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public final class CurrentUser {
    // Using a consistent UUID for demonstration purposes
    // In a real application, this would come from a security context
    private final UUID userId = UUID.fromString("a1b2c3d4-e5f6-7890-1234-567890abcdef");

    public UUID getUserId() {
        return userId;
    }
}
