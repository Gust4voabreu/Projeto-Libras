package br.com.librassign.auth.config;

import br.com.librassign.auth.security.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro executado em toda requisição: lê o header Authorization,
 * extrai o JWT (se houver), valida e popula o SecurityContext.
 *
 * Se não houver token ou for inválido, simplesmente segue a cadeia
 * sem autenticar — quem decide se a rota exige autenticação é o
 * SecurityConfig (authorizeHttpRequests).
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader(HEADER);

        if (header == null || !header.startsWith(PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(PREFIX.length());

        if (jwtService.isTokenValid(token) && !jwtService.isRefreshToken(token)) {
            String email = jwtService.extractEmail(token);
            String role = jwtService.extractRole(token);

            var authority = new SimpleGrantedAuthority("ROLE_" + role);
            var authToken = new UsernamePasswordAuthenticationToken(
                    email, null, List.of(authority)
            );

            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }
}
