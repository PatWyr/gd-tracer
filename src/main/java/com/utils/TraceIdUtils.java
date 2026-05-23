package com.utils;

import com.trace.TraceContext;
import io.muserver.MuRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TraceIdUtils {
    public final static String TRACE_ID_HEADER = "TRACE_ID_HEADER";
    private final static Logger logger = LoggerFactory.getLogger(TraceIdUtils.class);

    public static String extractTraceFromHeader(MuRequest muRequest) {
        var traceId = muRequest.headers().get(TRACE_ID_HEADER);
        if (traceId == null || traceId.isBlank()) {
            var newTraceId = TraceContext.createNewTrace();
            logger.info("TraceId not found in header, creating new trace: {}", newTraceId);
            return newTraceId;
        }
        return TraceContext.createNewTrace(traceId);
    }
}
