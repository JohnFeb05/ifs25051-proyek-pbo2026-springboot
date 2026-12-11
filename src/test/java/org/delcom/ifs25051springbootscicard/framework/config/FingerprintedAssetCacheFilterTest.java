package org.delcom.ifs25051springbootscicard.framework.config;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void recognizesFingerprintedAssetPaths() {
        assertTrue(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/client-AbCd1234.js"));
        assertTrue(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/styles-AbCd1234.css"));
        assertTrue(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/dir/sub-AbCd1234.js"));
        assertTrue(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/c-Ab_Cd12.js"));
        assertTrue(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/\u00e9-AbCd1234.js"));
    }

    @Test
    void rejectsPathsWithoutValidFingerprint() {
        assertFalse(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/client.js"));
        assertFalse(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/client-AbCd1234.map"));
        assertFalse(FingerprintedAssetCacheFilter.isFingerprintedAsset("/other/client-AbCd1234.js"));
        assertFalse(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/-AbCd1234.js"));
        assertFalse(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/client-Ab.js"));
        assertFalse(FingerprintedAssetCacheFilter.isFingerprintedAsset("/VAADIN/build/a-Ab$Cd1234.js"));
    }
}
