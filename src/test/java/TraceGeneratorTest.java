import com.trace.TraceGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TraceGeneratorTest {

    private final static String UUID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$";

    private final static String TRACEPARENT_REGEX =
            "^00-[0-9a-fA-F]{32}-[0-9a-fA-F]{16}-01";

    @Test
    public void traceGeneratorTest() {
        // given
        var traceGeneratorUuid = TraceGenerator.UUID_MODE;
        var traceGeneratorTraceId = TraceGenerator.TRACE_ID_MODE;
        // when
        var initialUuidTrace = traceGeneratorUuid.generate(null);
        var initialTraceId = traceGeneratorTraceId.generate(null);
        var nextUuidTrace = traceGeneratorUuid.generate(initialUuidTrace);
        var nextTraceId = traceGeneratorTraceId.generate(initialTraceId);
        // then

        assertAll(
                () -> assertTrue(initialTraceId.matches(TRACEPARENT_REGEX)),
                () -> assertTrue(initialUuidTrace.matches(UUID_REGEX)),
                () -> assertEquals(nextUuidTrace, initialUuidTrace),
                () -> assertEquals(Utils.parse(nextTraceId).version(), Utils.parse(initialTraceId).version()),
                () -> assertEquals(Utils.parse(nextTraceId).traceId(), Utils.parse(initialTraceId).traceId()),
                () -> assertNotEquals(Utils.parse(nextTraceId).spanId(), Utils.parse(initialTraceId).spanId()),
                () -> assertEquals(Utils.parse(nextTraceId).flags(), Utils.parse(initialTraceId).flags())
        );
    }



}
