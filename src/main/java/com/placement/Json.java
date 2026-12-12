package com.placement;

import java.util.*;
import java.util.stream.Collectors;

/** Tiny JSON writer so the project needs no external libraries. */
public final class Json {
    private Json() {}

    public static String write(Object o) {
        if (o == null) return "null";
        if (o instanceof Number || o instanceof Boolean) return o.toString();
        if (o instanceof Map<?, ?> m) {
            return m.entrySet().stream()
                .map(e -> write(String.valueOf(e.getKey())) + ":" + write(e.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
        }
        if (o instanceof Collection<?> c) {
            return c.stream().map(Json::write).collect(Collectors.joining(",", "[", "]"));
        }
        return "\"" + o.toString().replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "") + "\"";
    }
}
