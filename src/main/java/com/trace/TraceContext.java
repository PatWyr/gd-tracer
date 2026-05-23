package com.trace;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public final class TraceContext {
    public static final ScopedValue<String> TRACE_ID =
            ScopedValue.newInstance();
    public static final String UNKNOWN_TRACE_ID = "UNKNOWN-TRACE-ID";
    // default generator
    private static volatile TraceGenerator traceGenerator = TraceGenerator.TRACE_ID_MODE;
    private static final Logger logger = LoggerFactory.getLogger(TraceContext.class);

    public TraceContext(TraceGenerator traceGenerator) {
        TraceContext.traceGenerator = traceGenerator;
    }

    // better always to set up before use
    public static void setGenerator(TraceGenerator newGenerator) {
        traceGenerator = newGenerator;
    }

    public void runWithTrace(
            String traceId,
            Runnable runnable
    ) {
        ScopedValue.where(TRACE_ID, traceGenerator.generate(traceId))
                .run(runnable);
    }

    public static void staticRunWithTrace(
            String traceId,
            Runnable runnable
    ) {
        ScopedValue.where(TRACE_ID, traceGenerator.generate(traceId))
                .run(runnable);
    }

    public void runWithTrace(Runnable runnable) {
        ScopedValue.where(TRACE_ID, traceGenerator.generate(null))
                .run(runnable);
    }

    public static void staticRunWithTrace(Runnable runnable) {
        ScopedValue.where(TRACE_ID, traceGenerator.generate(null))
                .run(runnable);
    }

    public <T, E extends Throwable> T callWithTrace(String traceId, ScopedValue.CallableOp<T, E> task) throws E {
        return ScopedValue.where(TRACE_ID, traceGenerator.generate(traceId))
                .call(task);
    }

    public static  <T, E extends Throwable> T staticCallWithTrace(String traceId, ScopedValue.CallableOp<T, E> task) throws E {
        return ScopedValue.where(TRACE_ID, traceGenerator.generate(traceId))
                .call(task);
    }

    public <T, E extends Throwable> T callWithTrace(ScopedValue.CallableOp<T, E> task) throws E {
        return ScopedValue.where(TRACE_ID, traceGenerator.generate(null))
                .call(task);
    }

    public static  <T, E extends Throwable> T staticCallWithTrace(ScopedValue.CallableOp<T, E> task) throws E {
        return ScopedValue.where(TRACE_ID, traceGenerator.generate(null))
                .call(task);
    }

    public static String supplyTrace() {
        return getTraceIdOrUnknown();
    }

    public static String supplyTraceOrCreateNew() {
        var traceId = getTraceIdOrUnknown();
        if(Objects.equals(traceId, UNKNOWN_TRACE_ID)) {
            logger.info("No traceId found, creating new trace");
            return createNewTrace();
        }
        return traceId;
    }

    private static String getTraceIdOrUnknown() {
        return TRACE_ID.orElse(UNKNOWN_TRACE_ID);
    }

    public static String createNewTrace() {
        return traceGenerator.generate(null);
    }

    public static String createNewTrace(String traceId) {
        return traceGenerator.generate(traceId);
    }
}
