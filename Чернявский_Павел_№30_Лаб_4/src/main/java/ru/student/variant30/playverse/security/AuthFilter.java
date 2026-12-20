package ru.student.variant30.playverse.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.student.variant30.playverse.entity.Account;
import ru.student.variant30.playverse.repository.AccountRepository;

import java.io.IOException;
import java.util.UUID;

@Component
public class AuthFilter extends OncePerRequestFilter {
    private final AccountRepository accountRepository;

    public AuthFilter(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        SecurityContextHolder.clear();
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader != null && !userIdHeader.isBlank()) {
            try {
                UUID id = UUID.fromString(userIdHeader.trim());
                accountRepository.findById(id).ifPresent(account -> {
                    if (Boolean.TRUE.equals(account.getIsLoggedIn())) {
                        SecurityContextHolder.set(new CurrentUser(
                                account.getId(), account.getEmail(), account.getFullName(), account.getRole()));
                    }
                });
            } catch (IllegalArgumentException ignored) {
                SecurityContextHolder.clear();
            }
        }
        chain.doFilter(request, response);
    }
}
