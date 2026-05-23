package com.trace;

public record TraceParent(String version, String traceId, String spanId, String flags) {
}
