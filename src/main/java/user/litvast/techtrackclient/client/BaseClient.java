package user.litvast.techtrackclient.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import user.litvast.techtrackclient.exception.*;
import user.litvast.techtrackclient.model.TokenStorage;
import user.litvast.techtrackclient.model.error.ValidationError;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public abstract class BaseClient {

    private final String URL = "http://localhost:8081";
    private final String CLIENT_PATH;
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public BaseClient(String clientPath) {
        this.CLIENT_PATH = clientPath;
    }

    public String getRequestWithParameterForString(String path, Object parameter, boolean withAuth) {
        return getRequestForString(path + "/" + parameter.toString(), withAuth);
    }

    public String getRequestForString(String path, boolean withAuth) {
        try {
            HttpRequest request = buildGetRequest(path, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);

            return response.body();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T getRequestWithQueryString(String path, String queryString, Class<T> responseClass, boolean withAuth) {
        return getRequest(path + "?" + queryString, responseClass, withAuth);
    }

    public <T> T getRequestWithQueryString(String path, String queryString, TypeReference<T> typeReference, boolean withAuth) {
        return getRequest(path + "?" + queryString, typeReference, withAuth);
    }

    public <T> T getRequestWithParameter(String path, Object parameter, Class<T> responseClass, boolean withAuth) {
        return getRequest(path + "/" + parameter.toString(), responseClass, withAuth);
    }

    public <T> T getRequest(String path, Class<T> responseClass, boolean withAuth) {
        try {
            HttpRequest request = buildGetRequest(path, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);

            return objectMapper.readValue(response.body(), responseClass);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T getRequest(String path, TypeReference<T> typeReference, boolean withAuth) {
        try {
            HttpRequest request = buildGetRequest(path, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);

            return objectMapper.readValue(response.body(), typeReference);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T postRequest(String path, Object object, Class<T> responseClass, boolean withAuth) {
        try {
            String jsonText = objectMapper.writeValueAsString(object);

            HttpRequest request = buildPostRequest(path, jsonText, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);

            return objectMapper.readValue(response.body(), responseClass);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void postRequestNoResponse(String path, Object object, boolean withAuth) {
        try {
            String jsonText = objectMapper.writeValueAsString(object);

            HttpRequest request = buildPostRequest(path, jsonText, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T putRequest(String path, Object object, Class<T> responseClass, boolean withAuth) {
        try {
            String jsonText = objectMapper.writeValueAsString(object);

            HttpRequest request = buildPutRequest(path, jsonText, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);

            return objectMapper.readValue(response.body(), responseClass);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteRequestWithParameter(String path, Object parameter, boolean withAuth) {
        deleteRequest(path + "/" + parameter.toString(), withAuth);
    }

    public void deleteRequest(String path, boolean withAuth) {
        try {
            HttpRequest request = buildDeleteRequest(path, withAuth);

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            checkResponseErrors(response);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private HttpRequest.Builder baseRequest(String path, boolean withAuth) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(URL + CLIENT_PATH + path));

        if (withAuth) builder.header("Authorization", "Bearer " + TokenStorage.INSTANCE.getAccessToken());

        return builder;
    }

    private HttpRequest buildGetRequest(String path, boolean withAuth) {
        return baseRequest(path, withAuth)
                .GET()
                .build();
    }

    private HttpRequest buildPostRequest(String path, String body, boolean withAuth) {
        return baseRequest(path, withAuth)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    private HttpRequest buildPutRequest(String path, String body, boolean withAuth) {
        return baseRequest(path, withAuth)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    private HttpRequest buildDeleteRequest(String path, boolean withAuth) {
        return baseRequest(path, withAuth)
                .DELETE()
                .build();
    }

    private static void checkResponseErrors(HttpResponse<String> response) throws IOException {
        if (response.statusCode() == 400) {
            String header = response.headers().firstValue("Content-Type").orElse("");

            if (header.contains("text/plain")) {
                throw new BusinessException(response.body());
            } else {
                List<ValidationError> errors = objectMapper.readValue(response.body(), new TypeReference<>() {
                });

                throw new ValidationException("Validation errors", errors);
            }
        } else if (response.statusCode() == 401) {
            throw new UnauthorizedException(response.body());
        } else if (response.statusCode() == 404) {
            throw new EntityNotFoundException(response.body());
        } else if (response.statusCode() == 500) {
            throw new InternalServerErrorException(response.body());
        } else if (response.statusCode() == 204) {
            throw new NoEntitiesFoundException(response.body());
        } else if (response.statusCode() != 200 && response.statusCode() != 201) {
            throw new RuntimeException("Unexpected status code: " + response.statusCode() +
                    ", body: " + response.body());
        }
    }
}
