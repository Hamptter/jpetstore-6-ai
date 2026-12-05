/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

/** Completed requests only; bounded memory, no credentials or upstream exception messages. */
@Service
public class SearchDiagnostics {
  private final Deque<Entry> recent = new ArrayDeque<>();
  private final ObjectMapper json = new ObjectMapper();

  public static class Trace {
    public final String id = UUID.randomUUID().toString();
    public final long started = System.nanoTime();
    public final String time = Instant.now().toString();
    public final String query;
    public String route = "VALIDATION", status = "STARTED";
    public int apiCalls, resultCount;
    private final List<Map<String, Object>> events = new ArrayList<>();

    public Trace(String query) {
      this.query = redact(query == null ? "" : query);
    }

    public void add(String stage, Object details) {
      if (events.size() < 150) {
        events.add(Map.of("stage", stage, "details", details));
      }
    }
  }

  public static class Entry {
    private final String id, time, query, route, status, details;
    private final int apiCalls, resultCount;
    private final long elapsedMs;

    Entry(Trace t, String details) {
      id = t.id;
      time = t.time;
      query = t.query;
      route = t.route;
      status = t.status;
      apiCalls = t.apiCalls;
      resultCount = t.resultCount;
      this.details = details;
      elapsedMs = (System.nanoTime() - t.started) / 1000000;
    }

    public String getId() {
      return id;
    }

    public String getTime() {
      return time;
    }

    public String getQuery() {
      return query;
    }

    public String getRoute() {
      return route;
    }

    public String getStatus() {
      return status;
    }

    public String getDetails() {
      return details;
    }

    public int getApiCalls() {
      return apiCalls;
    }

    public int getResultCount() {
      return resultCount;
    }

    public long getElapsedMs() {
      return elapsedMs;
    }
  }

  public synchronized void finish(Trace t) {
    String details;
    try {
      details = redact(json.writerWithDefaultPrettyPrinter().writeValueAsString(t.events));
    } catch (Exception e) {
      details = "Trace serialization failed";
    }
    Entry entry = new Entry(t, details);
    recent.addFirst(entry);
    while (recent.size() > 100) {
      recent.removeLast();
    }
    // Queries and model text stay in the local-only diagnostics page, not the terminal log.
    org.slf4j.LoggerFactory.getLogger(SearchDiagnostics.class).info(
        "Search id={} route={} status={} results={} apiCalls={} elapsedMs={}", entry.id, entry.route, entry.status,
        entry.resultCount, entry.apiCalls, entry.elapsedMs);
  }

  public synchronized List<Entry> recent() {
    return new ArrayList<>(recent);
  }

  public static String redact(String text) {
    String safe = text.replaceAll("(?i)sk-[a-z0-9_-]+", "[REDACTED_KEY]").replaceAll("(?i)Bearer\\s+\\S+",
        "Bearer [REDACTED]");
    return safe.length() > 30000 ? safe.substring(0, 30000) + " [truncated]" : safe;
  }
}
