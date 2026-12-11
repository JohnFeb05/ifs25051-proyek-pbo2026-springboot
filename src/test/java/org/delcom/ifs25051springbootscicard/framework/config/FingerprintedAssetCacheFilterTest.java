package org.delcom.ifs25051springbootscicard.framework.config;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FingerprintedAssetCacheFilterTest {
    private final FingerprintedAssetCacheFilter filter = new FingerprintedAssetCacheFilter();

    @Test
    void cachesFingerprintVaadinBuildAssetsForOneYear() throws Exception {
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/context/VAADIN/build/client-AbCd1234.js");
        request.setContextPath("/context");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            HttpServletResponse httpResponse = (HttpServletResponse) servletResponse;
            httpResponse.setHeader("Cache-Control", "max-age=3600");
            httpResponse.setHeader("Content-Type", "application/javascript");
            httpResponse.addHeader("Cache-Control", "private");
            httpResponse.addHeader("X-Asset", "fingerprinted");
        });

        assertEquals("public, max-age=31536000, immutable", response.getHeader("Cache-Control"));
        assertEquals("application/javascript", response.getHeader("Content-Type"));
        assertEquals("fingerprinted", response.getHeader("X-Asset"));
    }

    @Test
    void leavesNonFingerprintAssetsAndOtherHeadersUnchanged() throws Exception {
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/VAADIN/build/client.js");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            HttpServletResponse httpResponse = (HttpServletResponse) servletResponse;
            httpResponse.setHeader("Cache-Control", "max-age=3600");
            httpResponse.setHeader("Content-Type", "application/javascript");
        });

        assertEquals("max-age=3600", response.getHeader("Cache-Control"));
        assertEquals("application/javascript", response.getHeader("Content-Type"));
    }
}
