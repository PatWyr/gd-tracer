import com.trace.TraceContext;
import com.trace.TraceGenerator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;


public class TraceContextInMethodsInDifferentThreadTest {

    private final TraceContext traceContextUUID = new TraceContext(TraceGenerator.UUID_MODE);
    private final TraceContext traceContextTraceId = new TraceContext(TraceGenerator.TRACE_ID_MODE);
    private final static ExecutorService executorService = Executors.newSingleThreadExecutor();


    @Test
    void runScopeWithExternalThread() throws InterruptedException {
        // given
        // when
        // then
        traceContextUUID.runWithTrace(() -> {
            executorService.submit(() -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertEquals(TraceContext.UNKNOWN_TRACE_ID, TraceContext.supplyTrace());
            });
        });
        traceContextTraceId.runWithTrace(() -> {
            executorService.submit(() -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertEquals(TraceContext.UNKNOWN_TRACE_ID, TraceContext.supplyTrace());
            });
        });
        // static method
        TraceContext.staticRunWithTrace(() -> {
            executorService.submit(() -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertEquals(TraceContext.UNKNOWN_TRACE_ID, TraceContext.supplyTrace());
            });
        });
        TraceContext.staticRunWithTrace(() -> {
            executorService.submit(() -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertEquals(TraceContext.UNKNOWN_TRACE_ID, TraceContext.supplyTrace());
            });
        });
        Thread.sleep(1000);
    }

    @Test
    void runScopeWithExternalThreadWrappedInMethod() throws InterruptedException {
        // given
        // when
        // then
        executorService.submit(() -> {
            traceContextUUID.callWithTrace(() -> {
                testMethod();
                return null;
            });
        });

        executorService.submit(() -> {
            traceContextTraceId.callWithTrace(() -> {
                testMethod();
                return null;
            });
        });
        // static method
        executorService.submit(() -> {
            TraceContext.staticCallWithTrace(() -> {
                staticTestMethod();
                return null;
            });
        });
        executorService.submit(() -> {
            TraceContext.staticCallWithTrace(() -> {
                staticTestMethod();
                return null;
            });
        });
        Thread.sleep(1000);
    }

    @AfterAll
    public static void tearDown() throws InterruptedException {
        Thread.sleep(1000);
        executorService.shutdown();
        executorService.awaitTermination(3, TimeUnit.SECONDS);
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
