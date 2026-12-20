package ru.student.variant30.playverse.security;

import ru.student.variant30.playverse.exception.AppException;

import java.util.Optional;

public final class SecurityContextHolder {
    private static final ThreadLocal<CurrentUser> CONTEXT = new ThreadLocal<>();

    private SecurityContextHolder() {}

    public static Optional<CurrentUser> get() {
        return Optional.ofNullable(CONTEXT.get());
    }

    public static void set(CurrentUser user) {
        CONTEXT.set(user);
    }

    public static void clear() {
        CONTEXT.remove();
    }

    /** Требует авторизации (вход выполнен). */
    public static CurrentUser requireAuthenticated() {
        return get().orElseThrow(() -> new AppException(AppException.ErrorCode.UNAUTHORIZED));
    }

    /** Требует одну из разрешённых ролей. */
    public static CurrentUser requireRole(String... allowedRoles) {
        CurrentUser user = requireAuthenticated();
        if (!user.hasAnyRole(allowedRoles)) {
            throw new AppException(AppException.ErrorCode.FORBIDDEN);
        }
        return user;
    }
}
