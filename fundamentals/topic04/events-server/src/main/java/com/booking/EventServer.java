package com.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

// Topic 4, part 2: POST with a JSON body, Jackson, and threads.
// Run (from the repo root):
//   ./mvnw -q -f fundamentals/topic04/events-server/pom.xml compile exec:java -Dexec.mainClass=com.booking.EventServer
//   add  -Dexec.args=single  to run with ONE thread (to see the slowness)
public class EventServer {

    // ConcurrentHashMap + AtomicInteger: safe when many threads use them at once
    static final Map<Integer, Event> EVENTS = new ConcurrentHashMap<>();
    static final AtomicInteger NEXT_ID = new AtomicInteger(100);
    static final ObjectMapper JSON = new ObjectMapper();      // Jackson: object <-> JSON

    public static void main(String[] args) throws Exception {
        EVENTS.put(42, new Event(42, "Coldplay Live", "Mumbai"));
        EVENTS.put(7, new Event(7, "Sunburn Festival", "Goa"));

        String mode = args.length > 0 ? args[0] : "threads";

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/events", EventServer::handleEvents);
        server.createContext("/slow", EventServer::handleSlow);

        if (mode.equals("threads")) {
            // a new (virtual) thread for every request -> requests run at the same time
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        }
        // else: no executor -> ONE thread handles every request, one after another

        server.start();
        System.out.println("Listening on http://localhost:8080 (mode: " + mode + ")");
    }

    // ---------------------------------------------------------------
    // /events  ->  GET list, GET by id, POST create
    // ---------------------------------------------------------------
    static void handleEvents(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        System.out.println(Thread.currentThread() + "  " + method + " " + path);

        try {
            if (method.equals("GET") && path.equals("/events")) {
                send(exchange, 200, new ArrayList<>(EVENTS.values()));

            } else if (method.equals("GET")) {
                int id = Integer.parseInt(path.substring("/events/".length()));
                Event event = EVENTS.get(id);
                if (event == null) send(exchange, 404, new ErrorResponse("Event " + id + " not found"));
                else send(exchange, 200, event);

            } else if (method.equals("POST") && path.equals("/events")) {
                createEvent(exchange);

            } else {
                send(exchange, 405, new ErrorResponse("Method " + method + " not allowed"));
            }
        } catch (NumberFormatException e) {
            send(exchange, 400, new ErrorResponse("Event id must be a number"));
        } catch (JsonProcessingException e) {
            send(exchange, 400, new ErrorResponse("Invalid JSON: " + e.getOriginalMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            send(exchange, 500, new ErrorResponse("Something went wrong"));
        }
    }

    static void createEvent(HttpExchange exchange) throws IOException {
        // 1. read the raw body bytes the client sent
        byte[] body = exchange.getRequestBody().readAllBytes();

        // 2. JSON text -> Java object (Jackson does the parsing)
        NewEvent request = JSON.readValue(body, NewEvent.class);

        // 3. validate by hand
        if (request.name() == null || request.name().isBlank()) {
            send(exchange, 400, new ErrorResponse("name is required"));
            return;
        }
        if (request.city() == null || request.city().isBlank()) {
            send(exchange, 400, new ErrorResponse("city is required"));
            return;
        }

        // 4. save with a new id
        int id = NEXT_ID.getAndIncrement();
        Event event = new Event(id, request.name(), request.city());
        EVENTS.put(id, event);

        // 5. 201 Created + where to find the new thing
        exchange.getResponseHeaders().set("Location", "/events/" + id);
        send(exchange, 201, event);
    }

    // ---------------------------------------------------------------
    // /slow  ->  pretends to be a slow database call (2 seconds)
    // ---------------------------------------------------------------
    static void handleSlow(HttpExchange exchange) throws IOException {
        System.out.println(Thread.currentThread() + "  started /slow");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        send(exchange, 200, Map.of("done", true));
    }

    // ---------------------------------------------------------------
    // Any Java object -> JSON response (Jackson handles quotes, escaping, lists...)
    // ---------------------------------------------------------------
    static void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    record Event(int id, String name, String city) { }
    record NewEvent(String name, String city) { }          // what the client sends (no id!)
    record ErrorResponse(String error) { }
}
