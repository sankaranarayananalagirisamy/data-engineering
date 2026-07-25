package com.example.java.streamsapi;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.*;

/**
 *  Implement 8 analytics methods over a list of log entries, using only the Streams API (no manual loops). 
    
    Rules / constraints
        Every method body must be a single stream pipeline (no for/while, no external mutable accumulators).
        Prefer the idiomatic collector/terminal for each task.
        Use primitive streams (mapToInt/mapToDouble) where numeric aggregation is involved.
        Return Optional where absence is possible; don't call .get() unguarded.
 */
public class LogAnalytics {

    static final class LogEntry {
        private final String level;
        private final String endpoint;
        private final int responseMs;
        private final String message;

        LogEntry(String level, String endpoint, int responseMs, String message) {
            this.level = level;
            this.endpoint = endpoint;
            this.responseMs = responseMs;
            this.message = message;
        }

        String level() {
            return level;
        }

        String endpoint() {
            return endpoint;
        }

        int responseMs() {
            return responseMs;
        }

        String message() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof LogEntry)) return false;
            LogEntry other = (LogEntry) o;
            return responseMs == other.responseMs
                && Objects.equals(level, other.level)
                && Objects.equals(endpoint, other.endpoint)
                && Objects.equals(message, other.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(level, endpoint, responseMs, message);
        }

        @Override
        public String toString() {
            return "LogEntry[level=" + level
                + ", endpoint=" + endpoint
                + ", responseMs=" + responseMs
                + ", message=" + message + "]";
        }
    }

    static List<LogEntry> sampleData() {
        return List.of(
            new LogEntry("INFO",  "/login",    120, "user login ok"),
            new LogEntry("INFO",  "/login",     80, "user login ok"),
            new LogEntry("ERROR", "/login",    450, "auth failed"),
            new LogEntry("WARN",  "/search",   300, "slow query"),
            new LogEntry("INFO",  "/search",    90, "search ok"),
            new LogEntry("ERROR", "/checkout", 800, "payment gateway timeout"),
            new LogEntry("ERROR", "/checkout", 600, "payment declined"),
            new LogEntry("INFO",  "/checkout", 200, "order placed"),
            new LogEntry("DEBUG", "/search",    40, "cache hit"),
            new LogEntry("WARN",  "/login",    250, "retry login"),
            new LogEntry("INFO",  "/search",   110, "search ok"),
            new LogEntry("ERROR", "/search",   500, "index unavailable")
        );
    }

    // ---------- IMPLEMENT THESE 8 METHODS WITH STREAMS ----------

    // T1 (Module 5): count of entries per log level -> {INFO=5, ERROR=4, WARN=2, DEBUG=1}
    static Map<String, Long> countByLevel(List<LogEntry> logs) {
        return logs.stream().collect(Collectors.groupingBy(entry -> entry.level, Collectors.counting()));
    }

    // T2 (Module 5+6): average responseMs per endpoint -> Map<endpoint, Double>
    static Map<String, Double> avgResponseByEndpoint(List<LogEntry> logs) {
        return logs.stream().collect(Collectors.groupingBy(entry -> entry.endpoint, Collectors.averagingDouble(event -> event.responseMs)));
    }

    // T3 (Module 3+5): the 2 endpoints with the HIGHEST average responseMs,
    //                  ordered slowest-first -> ["/checkout", "/login"]
    static List<String> topSlowestEndpoints(List<LogEntry> logs, int n) {
        Map<String, Double> avgResponseTimePerEndpoint = logs.stream().collect(Collectors.groupingBy(entry -> entry.endpoint, Collectors.averagingDouble(event -> event.responseMs)));
        return avgResponseTimePerEndpoint.entrySet().stream()
                .sorted((e1, e2) -> -Double.compare(e1.getValue(), e2.getValue()))
                .limit(n)
                .map(e -> e.getKey())
                .collect(Collectors.toList());            
    }

    // T4 (Module 5): ERROR messages grouped by endpoint -> Map<endpoint, List<message>>
    static Map<String, List<String>> errorMessagesByEndpoint(List<LogEntry> logs) {
        return logs.stream().filter(e -> e.level.equals("ERROR")).collect(Collectors.groupingBy(e -> e.endpoint, Collectors.mapping(e -> e.message, Collectors.toList())));            
    }

    // T5 (Module 6): overall response-time stats in ONE pass (count/sum/min/max/avg)
    static IntSummaryStatistics responseStats(List<LogEntry> logs) {
        return logs.stream().collect(Collectors.summarizingInt(e -> e.responseMs));
    }

    // T6 (Module 5): partition entries into slow (responseMs >= threshold) vs fast,
    //                returning counts -> {false=<fast>, true=<slow>}
    static Map<Boolean, Long> partitionBySlow(List<LogEntry> logs, int threshold) {
        return logs.stream().collect(Collectors.partitioningBy(e -> e.responseMs >= threshold, Collectors.counting()));
    }

    // T7 (Module 4): find ANY error entry for a given endpoint -> Optional<LogEntry>
    static Optional<LogEntry> findAnyError(List<LogEntry> logs, String endpoint) {
        return logs.stream().filter(e -> e.endpoint.equals(endpoint) && e.level.equals("ERROR")).findAny();
    }

    // T8 (Module 3+4): number of DISTINCT endpoints that produced at least one ERROR -> 3
    static long endpointsWithErrors(List<LogEntry> logs) {
        return logs.stream().filter(e -> e.level.equals("ERROR")).map(e -> e.endpoint).distinct().count();
    }

    // ---------- VERIFICATION HARNESS (do not modify) ----------

    public static void main(String[] args) {
        List<LogEntry> logs = sampleData();
        int pass = 0, total = 0;

        total++; if (check("T1 countByLevel",
            countByLevel(logs),
            Map.of("INFO", 5L, "ERROR", 4L, "WARN", 2L, "DEBUG", 1L))) pass++;

        total++; if (check("T2 avgResponseByEndpoint",
            avgResponseByEndpoint(logs),
            Map.of("/login", 225.0, "/search", 208.0, "/checkout", 1600.0 / 3))) pass++;

        total++; if (check("T3 topSlowestEndpoints(2)",
            topSlowestEndpoints(logs, 2),
            List.of("/checkout", "/login"))) pass++;

        total++; if (check("T4 errorMessagesByEndpoint",
            errorMessagesByEndpoint(logs),
            Map.of(
                "/login",    List.of("auth failed"),
                "/checkout", List.of("payment gateway timeout", "payment declined"),
                "/search",   List.of("index unavailable")))) pass++;

        IntSummaryStatistics st = responseStats(logs);
        total++; if (check("T5 responseStats.count", st == null ? null : st.getCount(), 12L)) pass++;
        total++; if (check("T5 responseStats.sum",   st == null ? null : st.getSum(),   3540L)) pass++;
        total++; if (check("T5 responseStats.min",   st == null ? null : st.getMin(),   40)) pass++;
        total++; if (check("T5 responseStats.max",   st == null ? null : st.getMax(),   800)) pass++;
        total++; if (check("T5 responseStats.avg",   st == null ? null : st.getAverage(), 295.0)) pass++;

        total++; if (check("T6 partitionBySlow(300)",
            partitionBySlow(logs, 300),
            Map.of(false, 7L, true, 5L))) pass++;

        total++; if (check("T7 findAnyError(/checkout).isPresent",
            findAnyError(logs, "/checkout").map(e -> e.level().equals("ERROR")).orElse(false),
            true)) pass++;
        total++; if (check("T7 findAnyError(/metrics).isEmpty",
            findAnyError(logs, "/metrics").isEmpty(),
            true)) pass++;

        total++; if (check("T8 endpointsWithErrors", endpointsWithErrors(logs), 3L)) pass++;

        System.out.println("\n==== " + pass + "/" + total + " checks passed ====");
    }

    static boolean check(String name, Object actual, Object expected) {
        boolean ok = Objects.equals(actual, expected)
            || (actual instanceof Double && expected instanceof Double
                && Math.abs((Double) actual - (Double) expected) < 1e-9);
        System.out.printf("[%s] %-40s expected=%s actual=%s%n",
            ok ? "PASS" : "FAIL", name, expected, actual);
        return ok;
    }
}