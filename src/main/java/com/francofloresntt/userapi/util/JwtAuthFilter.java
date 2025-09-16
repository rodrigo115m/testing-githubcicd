package com.francofloresntt.userapi.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.francofloresntt.userapi.entity.User;
import com.francofloresntt.userapi.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public JwtAuthFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private static final Pattern USER_ID_PATH =
            Pattern.compile("^/api/users/([0-9a-fA-F-]{36})/?$");

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {

        final String path = req.getRequestURI();

        boolean isPublic =
                ("/api/users/register".equals(path) && HttpMethod.POST.matches(req.getMethod())) ||
                        path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") ||
                        path.startsWith("/h2-console") || HttpMethod.OPTIONS.matches(req.getMethod());

        if (isPublic) {
            chain.doFilter(req, res);
            return;
        }

        // 1) Header Authorization: Bearer <token>
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            unauthorized(res, "No autorizado: falta header Bearer");
            return;
        }
        String token = header.substring(7);

        if (!JwtUtil.validate(token)) {
            unauthorized(res, "No autorizado: token inválido");
            return;
        }

        String email = JwtUtil.getSubject(token);
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) {
            unauthorized(res, "No autorizado: usuario inexistente");
            return;
        }
        User user = opt.get();

        if (!user.isActive()) {
            unauthorized(res, "No autorizado: usuario inactivo");
            return;
        }
        if (user.getToken() == null || !token.equals(user.getToken())) {
            unauthorized(res, "No autorizado: token no coincide");
            return;
        }

        var m = USER_ID_PATH.matcher(path);
        if (m.matches()) {
            try {
                UUID pathId = UUID.fromString(m.group(1));
                if (!pathId.equals(user.getId())) {
                    forbidden(res, "No autorizado: dueño del recurso no coincide");
                    return;
                }
            } catch (IllegalArgumentException ex) {
                forbidden(res, "No autorizado: id inválido");
                return;
            }
        }

        var auth = new UsernamePasswordAuthenticationToken(email, null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        chain.doFilter(req, res);
    }

    private void unauthorized(HttpServletResponse res, String msg) throws IOException {
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setContentType("application/json");
        mapper.writeValue(res.getWriter(), Map.of("mensaje", msg));
    }

    private void forbidden(HttpServletResponse res, String msg) throws IOException {
        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
        res.setContentType("application/json");
        mapper.writeValue(res.getWriter(), Map.of("mensaje", msg));
    }
}
