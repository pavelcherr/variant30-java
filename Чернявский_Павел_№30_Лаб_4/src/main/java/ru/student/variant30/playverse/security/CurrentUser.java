package ru.student.variant30.playverse.security;

import java.util.UUID;


public record CurrentUser(UUID id, String email, String fullName, String role) {
    public boolean isAdmin() { return "ADMIN".equals(role); }
    public boolean isModerator() { return "MODERATOR".equals(role); }
    public boolean isPlayer() { return "USER".equals(role); }
    public boolean hasAnyRole(String... roles) {
        for (String r : roles) if (r.equals(role)) return true;
        return false;
    }
}
