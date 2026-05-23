import com.trace.TraceParent;

public class Utils {
    public static TraceParent parse(String value) {
        String v = value.trim();
        String[] parts = v.split("-");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid traceparent: " + value);
        }
        return new TraceParent(parts[0], parts[1], parts[2], parts[3]);
    }
}
