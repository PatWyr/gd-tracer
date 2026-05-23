import com.executor.TraceExecutor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mu.TraceHandler;
import com.trace.TraceContext;
import io.muserver.MuServer;
import okhttp3.Response;
import org.apache.commons.lang3.time.StopWatch;
import org.junit.jupiter.api.Test;
import tools.jackson.jakarta.rs.json.JacksonJsonProvider;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static io.muserver.rest.RestHandlerBuilder.restHandler;
import static org.junit.jupiter.api.Assertions.*;

public class MuTest {


    @Test
    void testSimpleMuServer() {
        var server = ServerUtils.httpsServerForTest()
                .addHandler(new TraceHandler(restHandler(new GreetingResource()).build()))
                .start();
        try (Response resp = ClientUtils.call(ClientUtils.request(server.uri().resolve("/greetings")))) {
            var traceIdFromResponse = resp.body().string();
            assertNotEquals(TraceContext.UNKNOWN_TRACE_ID, traceIdFromResponse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            server.stop();
        }
    }


    @Test
    void testSimpleMuServerWithOkHttpInterceptor() {
        var server = ServerUtils.httpsServerForTest()
                .addHandler(new TraceHandler(restHandler(new GreetingResource()).build()))
                .start();
        var okHttpClient = ClientUtils.clientWithInterceptor();
        try (Response resp = ClientUtils.call(okHttpClient, ClientUtils.request(server.uri().resolve("/greetings")))) {
            var traceIdFromResponse = resp.body().string();
            assertNotEquals(TraceContext.UNKNOWN_TRACE_ID, traceIdFromResponse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            server.stop();
        }
    }

    @Test
    void testHeavyMuServerWithOkHttpInterceptor() {
        var objectMapper = new ObjectMapper();
        JacksonJsonProvider jacksonJsonProvider = new JacksonJsonProvider();
        var server = ServerUtils.httpsServerForTest()
                .addHandler(new TraceHandler(restHandler(new HeavyGreetingResource(new TraceExecutor(Executors.newVirtualThreadPerTaskExecutor()))).addCustomWriter(jacksonJsonProvider).build()))
                .start();
        var okHttpClient = ClientUtils.clientWithInterceptor();
        try (Response resp = ClientUtils.call(okHttpClient, ClientUtils.request(server.uri().resolve("/greetings")))) {
            Set<String> traceIdsFromResponse = objectMapper.readValue(resp.body().string(), new TypeReference<Set<String>>() {
            });
            var anyUnknown = traceIdsFromResponse.stream().anyMatch(id -> id.equals(TraceContext.UNKNOWN_TRACE_ID));
            var size = traceIdsFromResponse.size();
            assertFalse(anyUnknown, "There should be no unknown trace ids, but there were: " + traceIdsFromResponse);
            assertEquals(1000, size, "There should be 1000 trace ids, but there were: " + traceIdsFromResponse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            server.stop();
        }
    }


    @Test
    void testHeavyMuServerWithOkHttpInterceptorTimeConsumption() {
        var stopper = new StopWatch();
        stopper.start();
        var objectMapper = new ObjectMapper();
        JacksonJsonProvider jacksonJsonProvider = new JacksonJsonProvider();
        var server = ServerUtils.httpsServerForTest()
                .addHandler(new TraceHandler(restHandler(new HeavyGreetingResource(new TraceExecutor(Executors.newVirtualThreadPerTaskExecutor()))).addCustomWriter(jacksonJsonProvider).build()))
                .start();
        var okHttpClient = ClientUtils.clientWithInterceptor();
        try (Response resp = ClientUtils.call(okHttpClient, ClientUtils.request(server.uri().resolve("/greetings")))) {
            Set<String> traceIdsFromResponse = objectMapper.readValue(resp.body().string(), new TypeReference<Set<String>>() {
            });
            var anyUnknown = traceIdsFromResponse.stream().anyMatch(id -> id.equals(TraceContext.UNKNOWN_TRACE_ID));
            var size = traceIdsFromResponse.size();
            assertFalse(anyUnknown, "There should be no unknown trace ids, but there were: " + traceIdsFromResponse);
            assertEquals(1000, size, "There should be 1000 trace ids, but there were: " + traceIdsFromResponse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            server.stop();
        }
        stopper.stop();
        // this is bad...
        assertTrue(stopper.getTime(TimeUnit.SECONDS) <= 3);
        System.out.println("Time consumption: " + stopper.getTime(TimeUnit.SECONDS));
    }
}
