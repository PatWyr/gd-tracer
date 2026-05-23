import com.executor.TraceExecutor;
import com.trace.TraceContext;
import com.trace.TraceParent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class TraceExecutorTest {
    private final static TraceExecutor singleTraceExecutor = new TraceExecutor(Executors.newSingleThreadExecutor());
    private final static TraceExecutor multiTraceExecutor = new TraceExecutor(Executors.newFixedThreadPool(10));
    private final static TraceExecutor virtualTraceExecutor = new TraceExecutor(Executors.newVirtualThreadPerTaskExecutor());

    @Test
    void runScopeWithTraceExecutor() throws InterruptedException {
        // given
        // when
        // then
        singleTraceExecutor.execute(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
        multiTraceExecutor.execute(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
        virtualTraceExecutor.execute(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
        });
        Thread.sleep(1000);
    }


    @Test
    void runScopeWithTraceExecutorNested() throws InterruptedException {
        // given
        // when
        // then
        singleTraceExecutor.execute(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
            String single = TraceContext.supplyTrace();
            virtualTraceExecutor.execute(TraceContext.supplyTrace(), () -> {
                String virtual = TraceContext.supplyTrace();
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertNotNull(TraceContext.supplyTrace());
                assertSameTraceDifferentSpan(single, virtual);
                multiTraceExecutor.execute(TraceContext.supplyTrace(), () -> {
                    String multi = TraceContext.supplyTrace();
                    System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                    assertNotNull(TraceContext.supplyTrace());
                    assertSameTraceDifferentSpan(virtual, multi);
                });
            });
        });
        Thread.sleep(1000);
    }

    @Test
    void runScopeWithTraceExecutorNestedWithNormalMethods() throws InterruptedException {
        // given
        // when
        // then
        singleTraceExecutor.execute(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
            String single = TraceContext.supplyTrace();
            virtualTraceExecutor.execute(() -> {
                String virtual = TraceContext.supplyTrace();
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertNotNull(TraceContext.supplyTrace());
                assertSameTraceDifferentSpan(single, virtual);
                multiTraceExecutor.execute(() -> {
                    String multi = TraceContext.supplyTrace();
                    System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                    assertNotNull(TraceContext.supplyTrace());
                    assertSameTraceDifferentSpan(virtual, multi);
                });
            });
        });
        Thread.sleep(1000);
    }


    @Test
    void callScopeWithTraceExecutorNested() throws InterruptedException {
        // given
        // when
        // then
        singleTraceExecutor.submit(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
            String single = TraceContext.supplyTrace();
            virtualTraceExecutor.submit(TraceContext.supplyTrace(), () -> {
                String virtual = TraceContext.supplyTrace();
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertNotNull(TraceContext.supplyTrace());
                assertSameTraceDifferentSpan(single, virtual);
                multiTraceExecutor.submit(TraceContext.supplyTrace(), () -> {
                    String multi = TraceContext.supplyTrace();
                    System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                    assertNotNull(TraceContext.supplyTrace());
                    assertSameTraceDifferentSpan(virtual, multi);
                });
            });
        });
        Thread.sleep(1000);
    }

    @Test
    void callScopeWithTraceExecutorNestedWithNormalMethods() throws InterruptedException {
        // given
        // when
        // then
        singleTraceExecutor.submit(() -> {
            System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
            assertNotNull(TraceContext.supplyTrace());
            String single = TraceContext.supplyTrace();
            virtualTraceExecutor.submit(() -> {
                String virtual = TraceContext.supplyTrace();
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                assertNotNull(TraceContext.supplyTrace());
                assertSameTraceDifferentSpan(single, virtual);
                multiTraceExecutor.submit(() -> {
                    String multi = TraceContext.supplyTrace();
                    System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                    assertNotNull(TraceContext.supplyTrace());
                    assertSameTraceDifferentSpan(virtual, multi);
                });
            });
        });
        Thread.sleep(1000);
    }

    static void assertSameTraceDifferentSpan(String parent, String child) {
        System.out.println("Asserting same trace different span: " + parent + " vs " + child + "");
        TraceParent p1 = Utils.parse(parent);
        TraceParent p2 = Utils.parse(child);
        assertEquals(p1.traceId(), p2.traceId(), "traceId must be the same");
        assertNotEquals(p1.spanId(), p2.spanId(), "spanId must be different");
        assertEquals(p1.version(), p2.version());
    }

    @AfterAll
    public static void tearDown() throws InterruptedException {
        singleTraceExecutor.shutdown();
        singleTraceExecutor.awaitTermination(3, TimeUnit.SECONDS);
        virtualTraceExecutor.shutdown();
        virtualTraceExecutor.awaitTermination(3, TimeUnit.SECONDS);
        multiTraceExecutor.shutdown();
        multiTraceExecutor.awaitTermination(3, TimeUnit.SECONDS);
    }

}
