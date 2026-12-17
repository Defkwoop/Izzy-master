package com.example.constructionsite;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class LoginThrottleFilter extends OncePerRequestFilter {

    private final AbuseProtection protection;
    private final String proxySecret;

    LoginThrottleFilter(
            AbuseProtection protection,
            String proxySecret) {

        this.protection = protection;
        this.proxySecret = proxySecret.trim();

        if (!this.proxySecret.isBlank()
                && this.proxySecret.length() < 32) {
            throw new IllegalArgumentException(
                    "The proxy secret must contain at least 32 characters.");
        }
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath()
                + (request.getPathInfo() == null
                        ? ""
                        : request.getPathInfo());

        boolean healthRequest =
                "GET".equals(request.getMethod())
                && "/healthz".equals(path);

        String suppliedToken =
                request.getHeader("X-Izzy-Proxy-Token");

        if (!healthRequest
                && !proxySecret.isBlank()
                && (suppliedToken == null
                || !MessageDigest.isEqual(
                        proxySecret.getBytes(StandardCharsets.UTF_8),
                        suppliedToken.getBytes(StandardCharsets.UTF_8)))) {

            response.setStatus(403);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("Forbidden");
            return;
        }

        if ("/admin/register".equals(path)
                || path.startsWith("/admin/register/")) {

            response.setStatus(404);
            return;
        }

        if ("POST".equals(request.getMethod())
                && "/login".equals(path)
                && !protection.allowLogin(
                        request.getParameter("username"),
                        request)) {

            response.setStatus(429);
            response.setHeader("Retry-After", "900");
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write(
                    "Previše pokušaja prijave. Pokušajte kasnije. / "
                    + "Too many sign-in attempts. Try again later.");
            return;
        }

        chain.doFilter(request, response);
    }
}
