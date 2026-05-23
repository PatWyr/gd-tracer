import com.trace.TraceContext;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;

@Path("/greetings")
class GreetingResource {
    @GET
    @Produces("text/plain;charset=utf-8")
    public String hello() {
        System.out.println("Controller Thread: " + Thread.currentThread().getName());
        System.out.println("traceId: " + TraceContext.supplyTrace());
        return TraceContext.supplyTrace();
    }
}
