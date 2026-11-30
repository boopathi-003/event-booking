// Topic 4, step 2: the JDK's built-in HTTP server + hand-made routing and JSON
// Run:   java fundamentals/topic04/Step2HttpServer.java
// Test:  curl -i http://localhost:8080/events
//        curl -i http://localhost:8080/events/42
//        curl -i http://localhost:8080/events/999
//        curl -i http://localhost:8080/events/abc
//        curl -i -X DELETE http://localhost:8080/events/42
// Stop:  Ctrl+C

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Step2HttpServer {

    // Our "database" for now: a Map in memory (Topic 2 collections!)
    static final Map<Integer, Event> EVENTS = new LinkedHashMap<>();

    public static void main(String[] args) throws Exception {
        EVENTS.put(42, new Event(42, "Coldplay Live", "Mumbai"));
        EVENTS.put(7, new Event(7, "Sunburn Festival", "Goa"));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/events", Step2HttpServer::handleEvents);   // every URL starting with /events
        server.start();
        System.out.println("Listening on http://localhost:8080/events ...");
    }

    // ---------------------------------------------------------------
    // ONE method receives EVERY /events request. We do the routing by hand.
    // ---------------------------------------------------------------
    static void handleEvents(HttpExchange exchange) throws java.io.IOException {
        String method = exchange.getRequestMethod();             // "GET", "POST", ...
        String path = exchange.getRequestURI().getPath();        // "/events" or "/events/42"
        System.out.println(method + " " + path);

        try {
            if (!method.equals("GET")) {
                send(exchange, 405, "{\"error\":\"Method " + method + " not allowed\"}");
                return;
            }

            if (path.equals("/events")) {                        // GET /events  -> list
                send(exchange, 200, toJson(new ArrayList<>(EVENTS.values())));
                return;
            }

            String idText = path.substring("/events/".length());  // GET /events/42 -> "42"
            int id = Integer.parseInt(idText);                    // "abc" -> NumberFormatException
            Event event = EVENTS.get(id);
            if (event == null) {
                send(exchange, 404, "{\"error\":\"Event " + id + " not found\"}");
                return;
            }
            send(exchange, 200, toJson(event));

        } catch (NumberFormatException e) {
            send(exchange, 400, "{\"error\":\"Event id must be a number\"}");
        } catch (Exception e) {
            e.printStackTrace();                                  // our bug -> log it
            send(exchange, 500, "{\"error\":\"Something went wrong\"}");
        }
    }

    // ---------------------------------------------------------------
    // JSON by hand: string gluing (fragile! see the lesson)
    // ---------------------------------------------------------------
    static String toJson(Event e) {
        return "{\"id\":" + e.id() + ",\"name\":\"" + e.name() + "\",\"city\":\"" + e.city() + "\"}";
    }

    static String toJson(List<Event> events) {
        List<String> parts = new ArrayList<>();
        for (Event e : events) parts.add(toJson(e));
        return "[" + String.join(",", parts) + "]";
    }

    // ---------------------------------------------------------------
    // Writing a response: status line + headers + body
    // ---------------------------------------------------------------
    static void send(HttpExchange exchange, int status, String json) throws java.io.IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}

record Event(int id, String name, String city) { }
