package org.delcom.ifs25051springbootscicard.framework.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class FingerprintedAssetCacheFilter extends OncePerRequestFilter {
    private static final String CACHE_CONTROL = "public, max-age=31536000, immutable";
    private static final int MIN_FINGERPRINT_LENGTH = 6;

    private final String buildPath;

    public FingerprintedAssetCacheFilter(
            @Value("${scicard.assets.build-path:/VAADIN/build/}") String buildPath) {
        this.buildPath = buildPath;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!isFingerprintedAsset(path)) {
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

    /**
     * Mengenali berkas hasil build Vaadin yang namanya memuat fingerprint, misalnya
     * /VAADIN/build/client-AbCd1234.js. Dibuat tanpa regex agar waktu prosesnya selalu linear.
     */
    boolean isFingerprintedAsset(String path) {
        int extension = extensionLength(path);
        if (extension == 0 || !path.startsWith(buildPath)) {
            return false;
        }
        int end = path.length() - extension;
        int first = end;
        while (first > buildPath.length() && isFingerprintChar(path.charAt(first - 1))) {
            first--;
        }
        int dash = path.lastIndexOf('-', end - MIN_FINGERPRINT_LENGTH - 1);
        return dash >= Math.max(first, buildPath.length() + 1);
    }

    private static int extensionLength(String path) {
        if (path.endsWith(".js")) {
            return 3;
        }
        if (path.endsWith(".css")) {
            return 4;
        }
        return 0;
    }

    private static boolean isFingerprintChar(char c) {
        return "-_".indexOf(c) >= 0 || (c < 128 && Character.isLetterOrDigit(c));
    }
}
