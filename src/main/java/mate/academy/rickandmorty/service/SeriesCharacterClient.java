package mate.academy.rickandmorty.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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
    private final ObjectMapper objectMapper;

    public List<SeriesCharacterResultDto> getSeriesCharacterList() {

        HttpClient httpClient = HttpClient.newHttpClient();

        HttpRequest getRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(URL))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    getRequest, HttpResponse.BodyHandlers.ofString());

            System.out.println(response.body());

            SeriesCharacterResponseDto responseDtos = objectMapper.readValue(
                    response.body(), SeriesCharacterResponseDto.class);

            System.out.println(responseDtos);

            return responseDtos.getResults().stream().toList();
        } catch (IOException e) {
            throw new RuntimeException("Can't load characters from external API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while loading characters", e);
        }
    }
}
