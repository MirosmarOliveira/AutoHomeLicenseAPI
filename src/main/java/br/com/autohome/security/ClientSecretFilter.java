package br.com.autohome.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Filtro de segurança para os endpoints públicos do cliente (mod Fabric).
 *
 * Todos os endpoints em /api/v1/licenses/** e /api/v1/client/**
 * exigem o header X-AH-Token com o shared secret configurado em application.properties.
 *
 * Isso impede que atacantes anônimos façam brute-force ou enumeração de licenças
 * mesmo sem ter um JWT de usuário.
 *
 * O segredo nunca é logado nem exposto nas respostas da API.
 */
@Component
public class ClientSecretFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_PREFIXES = Set.of(
            "/api/v1/licenses/validate",
            "/api/v1/licenses/heartbeat",
            "/api/v1/client/"
    );

    @Value("${autohome.client.secret}")
    private String clientSecret;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();
        boolean isProtected = PROTECTED_PREFIXES.stream().anyMatch(path::startsWith);

        if (!isProtected) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = request.getHeader("X-AH-Token");
        if (token == null || !token.equals(clientSecret)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
