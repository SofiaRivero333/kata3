package software.ulpgc.katas;

import software.ulpgc.katas.adapters.JsonUserDeserializer;
import software.ulpgc.katas.adapters.JsonUserSerializer;
import software.ulpgc.katas.model.User;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;

public class Main {
    private static final String DEFAULT_URL =
            "https://gist.githubusercontent.com/THowland1/"
                    + "a527d341bf9d96542a7ddd7574f8fffe/raw/people.json";

    public static void main(String[] args) {
        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build()) {

            String address = args.length > 0 ? args[0] : DEFAULT_URL;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(address))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "El servicio respondió con HTTP " + response.statusCode() + "."
                );
            }

            String json = response.body();

            List<User> users =
                    new JsonUserDeserializer().deserialize(json);

            JsonUserSerializer serializer =
                    new JsonUserSerializer();

            serializer.serialize(users, System.out);

            try (OutputStream output =
                         new FileOutputStream("users-output.json")) {
                serializer.serialize(users, output);
            }

        } catch (HttpTimeoutException e) {
            System.err.println("Error: el servicio no respondió a tiempo.");
            System.exit(1);

        } catch (ConnectException e) {
            System.err.println("Error: no se pudo conectar con el servicio.");
            System.exit(1);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error: peticion interrumpida.");
            System.exit(1);

        } catch (IOException e) {
            System.err.println("Error de entrada o salida: " + e.getMessage());
            System.exit(1);

        } catch (RuntimeException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
