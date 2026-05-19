package com.luxecart.gateway.util;

import java.util.List;
import org.springframework.http.server.PathContainer;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

public final class PathMatcherUtil {

    private static final PathPatternParser PARSER = new PathPatternParser();

    private PathMatcherUtil() {
    }

    public static boolean matchesAny(String path, List<String> patterns) {
        PathContainer pathContainer = PathContainer.parsePath(path);
        return patterns.stream()
                .map(PARSER::parse)
                .anyMatch(pattern -> pattern.matches(pathContainer));
    }
}
