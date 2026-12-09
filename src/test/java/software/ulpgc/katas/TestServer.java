package software.ulpgc.katas;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public class TestServer {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8081), 0
        );

        String users = Files.readString(Path.of("users.json"));

        server.createContext("/users",
                exchange -> reply(exchange, 200, users));

        server.createContext("/http-error",
                exchange -> reply(exchange, 503, "No disponible"));

        server.createContext("/invalid-json",
                exchange -> reply(exchange, 200, "["));

        server.createContext("/empty-body",
                exchange -> reply(exchange, 200, ""));

        server.createContext("/empty-list",
                exchange -> reply(exchange, 200, "[]"));

        server.createContext("/slow", exchange -> {
            try {
                Thread.sleep(25_000);
                reply(exchange, 200, users);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                exchange.close();
            }
        });

        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();

        System.out.println("Servidor de pruebas: http://localhost:8081");
    }

    private static void reply(
            HttpExchange exchange,
            int status,
            String body
    ) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=utf-8"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}