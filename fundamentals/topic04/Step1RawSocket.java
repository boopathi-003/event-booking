// Topic 4, step 1: an HTTP server from a raw TCP socket (no libraries at all)
// Proves that HTTP is just text going over a connection.
// Run:   java fundamentals/topic04/Step1RawSocket.java
// Test:  open http://localhost:8080/events in a browser, or: curl -i http://localhost:8080/events
// Stop:  Ctrl+C

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Step1RawSocket {

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(8080);           // "open the shop door" on port 8080
        System.out.println("Listening on http://localhost:8080 ...");

        while (true) {                                          // serve customers forever
            Socket client = server.accept();                    // WAIT here until someone connects
            handle(client);
        }
    }

    static void handle(Socket client) throws Exception {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));

        // 1. READ the request: plain text lines, ending with an empty line
        System.out.println("\n----- REQUEST ARRIVED -----");
        String line;
        while ((line = in.readLine()) != null && !line.isEmpty()) {
            System.out.println("> " + line);
        }

        // 2. WRITE the response: also plain text, in the exact format HTTP expects
        String body = "[{\"id\":42,\"name\":\"Coldplay Live\",\"city\":\"Mumbai\"}]";
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);

        String response =
                "HTTP/1.1 200 OK\r\n" +                                   // status line
                "Content-Type: application/json\r\n" +                    // headers...
                "Content-Length: " + bodyBytes.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";                                                   // empty line = headers done

        OutputStream out = client.getOutputStream();
        out.write(response.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);                                             // then the body
        out.flush();
        client.close();
        System.out.println("----- RESPONSE SENT: 200 OK -----");
    }
}
