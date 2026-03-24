package com.dealer.inventory.security;

import com.dealer.inventory.exception.TenantMissingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Enforces {@code X-Tenant-Id} on tenant-scoped routes (see {@link com.dealer.inventory.config.WebMvcConfig}).
 * Despite the name, this is implemented as an MVC interceptor so errors map cleanly to {@code @ControllerAdvice}.
 */
@Component
public class TenantFilter implements HandlerInterceptor {

    public static final String TENANT_HEADER = "X-Tenant-Id";

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        if (shouldSkipTenant(request)) {
            return true;
        }
        String raw = request.getHeader(TENANT_HEADER);
        if (raw == null || raw.isBlank()) {
            throw new TenantMissingException();
        }
        TenantContext.setTenantId(raw.trim());
        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) {
        TenantContext.clear();
    }

    private boolean shouldSkipTenant(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/admin")
                || path.startsWith("/error")
                || path.startsWith("/h2-console")
                || path.startsWith("/actuator");
    }
}
