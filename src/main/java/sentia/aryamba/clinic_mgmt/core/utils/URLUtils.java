package sentia.aryamba.clinic_mgmt.core.utils;

import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

public final class URLUtils {

    private URLUtils() {
        // Prevent instantiation
    }

    /**
     * Normalizes the base URL by removing trailing slashes
     * <p>
     * Example: normalizeBaseUrl("https://example.com/") returns "https://example.com"
     */
    public static String normalizeBaseUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        return url.replaceAll("/+$", "");
    }

    /**
     * Normalizes path by removing leading and trailing slashes
     * <p>
     * Example: normalizePath("/api/users/") returns "api/users"
     */
    public static String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        return path.replaceAll("^/+|/+$", "");
    }

    /**
     * Builds a URL by joining base URL and path segments
     * <p>
     * Example: joinPath("https://example.com", "api", "users", "123") returns "https://example.com/api/users/123"
     */
    public static String joinPath(String base, String... pathSegments) {
        if (base == null || base.isEmpty()) {
            return base;
        }

        StringBuilder urlBuilder = new StringBuilder(normalizeBaseUrl(base));

        for (String segment : pathSegments) {
            if (segment != null && !segment.isEmpty()) {
                String normalizedSegment = normalizePath(segment);
                if (!normalizedSegment.isEmpty()) {
                    urlBuilder.append("/").append(normalizedSegment);
                }
            }
        }

        return urlBuilder.toString();
    }

    /**
     * Builds a complete URL with base, path, and query parameters
     * <p>
     * Example: buildUrl("https://example.com", "/search", Map.of("q", "java", "page", "1"))
     * returns "https://example.com/search?q=java&page=1"
     */
    public static String buildUrl(String baseUrl, String path, Map<String, String> queryParams) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl)
                .path(path);

        if (queryParams != null && !queryParams.isEmpty()) {
            queryParams.forEach(builder::queryParam);
        }

        return builder.build().toUriString();
    }
}
