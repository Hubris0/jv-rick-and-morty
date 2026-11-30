package mate.academy.rickandmorty.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.rickandmorty.dto.external.SeriesCharacterResponseDto;
import mate.academy.rickandmorty.dto.external.SeriesCharacterResultDto;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@Component
public class SeriesCharacterClient {

    private static final String URL = "https://rickandmortyapi.com/api/character";
    private static final int HTTP_OK = 200;
    private final ObjectMapper objectMapper;

    public List<SeriesCharacterResultDto> getSeriesCharacterList() {

        HttpClient httpClient = HttpClient.newHttpClient();

        List<SeriesCharacterResultDto> characters = new ArrayList<>();

        String nextUrl = URL;
        while (nextUrl != null) {
            SeriesCharacterResponseDto page = fetchPage(httpClient, nextUrl);
            if (page.getResults() != null) {
                characters.addAll(page.getResults());
            }
            nextUrl = page.getInfo() == null ? null : page.getInfo().next();
        }
        return characters;
    }

    private SeriesCharacterResponseDto fetchPage(HttpClient httpClient, String url) {
        HttpRequest getRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    getRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != HTTP_OK) {
                throw new RuntimeException("Unexpected status " + response.statusCode()
                        + " while loading characters from " + url);
            }
            return objectMapper.readValue(response.body(), SeriesCharacterResponseDto.class);
        } catch (IOException e) {
            throw new RuntimeException("Can't load characters from external API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while loading characters", e);
        }
    }
}
