package com.mu;

import com.trace.TraceContext;
import com.utils.TraceIdUtils;
import io.muserver.MuHandler;
import io.muserver.MuRequest;
import io.muserver.MuResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TraceHandler implements MuHandler {
    private final Logger logger = LoggerFactory.getLogger(TraceHandler.class);
    private final MuHandler next;

    public TraceHandler(MuHandler next) {
        this.next = next;
    }

    @Override
    public boolean handle(MuRequest muRequest, MuResponse muResponse) throws Exception {
        var traceId = TraceIdUtils.extractTraceFromHeader(muRequest);
        logger.info("Request: {} {}, traced by: {}", muRequest.method(), muRequest.uri(), traceId);
        return TraceContext.staticCallWithTrace(traceId, () -> next.handle(muRequest, muResponse));
    }
}
