package com.utils;

import com.trace.TraceContext;
import okhttp3.Interceptor;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import static com.utils.TraceIdUtils.TRACE_ID_HEADER;

public class SupplyTraceOkHttp implements Interceptor {
    private static final Logger logger = LoggerFactory.getLogger(SupplyTraceOkHttp.class);
    @NotNull
    @Override
    public Response intercept(@NotNull Chain chain) throws IOException {
        var request = chain.request();
        var traceId = TraceContext.supplyTraceOrCreateNew();
        logger.info("Adding traceId: {} to request", traceId);
        System.out.println("Adding traceId: " + traceId + " to request");
        var newRequest = request.newBuilder()
                .addHeader(TRACE_ID_HEADER, traceId)
                .build();
        return chain.proceed(newRequest);
    }
}
