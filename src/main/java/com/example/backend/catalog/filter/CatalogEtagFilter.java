package com.example.backend.catalog.filter;

import com.example.backend.common.web.ApiPaths;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

/**
 * Adds an ETag to catalog responses: when nothing changed, the client gets
 * 304 Not Modified instead of downloading the catalogs again.
 */
@Component
public class CatalogEtagFilter extends ShallowEtagHeaderFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith(ApiPaths.CATALOGS);
    }
}
