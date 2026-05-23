import com.trace.TraceContext;
import com.trace.TraceGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class TraceContextInMethodsTest {

    private final TraceContext traceContextUUID = new TraceContext(TraceGenerator.UUID_MODE);
    private final TraceContext traceContextTraceId = new TraceContext(TraceGenerator.TRACE_ID_MODE);


    @Test
    void runScopeWithGetTraceIdOrUnknown() {
        // given
        // when
        // then
        traceContextUUID.runWithTrace(() -> {
            System.out.println("UUID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
        traceContextTraceId.runWithTrace(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
        // static method
        TraceContext.staticRunWithTrace(() -> {
            System.out.println("UUID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
        TraceContext.staticRunWithTrace(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
    }

    @Test
    void callScopeWithGetTraceIdOrUnknown() {
        // given
        // when
        // then
        traceContextUUID.callWithTrace(() -> {
            testMethod();
            return null;
        });
        traceContextTraceId.callWithTrace(() -> {
            testMethod();
            return null;
        });
        // static method
        TraceContext.staticCallWithTrace(() -> {
            staticTestMethod();
            return null;
        });
        TraceContext.staticCallWithTrace(() -> {
            staticTestMethod();
            return null;
        });
    }

    private static void staticTestMethod() {
        System.out.println("traceId: " + TraceContext.supplyTrace());
        assertNotNull(TraceContext.supplyTrace());
    }

    private void testMethod() {
        System.out.println("traceId: " + TraceContext.supplyTrace());
        assertNotNull(TraceContext.supplyTrace());
    }


}
