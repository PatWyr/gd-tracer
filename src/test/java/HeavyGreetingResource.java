import com.executor.TraceExecutor;
import com.trace.TraceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

@Path("/greetings")
class HeavyGreetingResource {

    private final TraceExecutor executorService;

    public HeavyGreetingResource(TraceExecutor executorService) {
        this.executorService = executorService;
    }

    @GET
    @Produces("application/json")
    public List<String> hello() throws InterruptedException {
        System.out.println("Controller Thread: " + Thread.currentThread().getName());
        System.out.println("traceId: " + TraceContext.supplyTrace());
        var traceIds = new CopyOnWriteArrayList<String>();
        for (int i = 0; i < 1000; i++) {
            executorService.execute(() -> {
                System.out.println("TRACE_ID traceId: " + TraceContext.supplyTrace());
                traceIds.add(TraceContext.supplyTrace());
            });
        }
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        return traceIds;
    }
}
