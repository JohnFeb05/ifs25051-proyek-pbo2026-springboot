package org.delcom.ifs25051springbootscicard.framework.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

@Component
public class FingerprintedAssetCacheFilter extends OncePerRequestFilter {
    private static final String CACHE_CONTROL = "public, max-age=31536000, immutable";
    private static final Pattern FINGERPRINTED_ASSET =
            Pattern.compile("^/VAADIN/build/.+-[A-Za-z0-9_-]{6,}\\.(?:js|css)$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!FINGERPRINTED_ASSET.matcher(path).matches()) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpServletResponseWrapper wrappedResponse = new HttpServletResponseWrapper(response) {
            @Override
            public void setHeader(String name, String value) {
                super.setHeader(name, "Cache-Control".equalsIgnoreCase(name)
                        ? CACHE_CONTROL : value);
            }

            @Override
            public void addHeader(String name, String value) {
                if ("Cache-Control".equalsIgnoreCase(name)) {
                    super.setHeader(name, CACHE_CONTROL);
                } else {
                    super.addHeader(name, value);
                }
            }
        };
        filterChain.doFilter(request, wrappedResponse);
    }
}
