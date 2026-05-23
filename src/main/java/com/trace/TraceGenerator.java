package com.trace;


public enum TraceGenerator {
    UUID_MODE {
        @Override
        public String generate(String traceId) {
            if (traceId != null) {
                return traceId;
            }
            return java.util.UUID.randomUUID().toString();
        }
    },
    // based on W3C Trace Context
    // always sample trace can be extended to avoid it but for now it's not needed'
    TRACE_ID_MODE {
        @Override
        public String generate(String traceParent) {
            String spanId = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            if (traceParent != null) {
                var traceParentParsed = parse(traceParent);
                return String.format("00-%s-%s-01", traceParentParsed.traceId(), spanId);
            }
            String newTraceId = java.util.UUID.randomUUID().toString().replace("-", "");
            return String.format("00-%s-%s-01", newTraceId, spanId);
        }
    };

    public abstract String generate(String traceId);

    private static TraceParent parse(String value) {
        String v = value.trim();
        String[] parts = v.split("-");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid traceparent: " + value);
        }
        return new TraceParent(parts[0], parts[1], parts[2], parts[3]);
    }
}
