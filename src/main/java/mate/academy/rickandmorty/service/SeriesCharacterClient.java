package mate.academy.rickandmorty.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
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
    private static final int HTTP_TOO_MANY_REQUESTS = 429;
    private static final int HTTP_SERVICE_UNAVAILABLE = 503;
    private static final int MAX_ATTEMPTS = 6;
    private static final long BASE_DELAY_MS = 2_000;
    private static final long MAX_DELAY_MS = 60_000;
    private static final long PAUSE_BETWEEN_PAGES_MS = 250;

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
            if (nextUrl != null) {
                sleep(PAUSE_BETWEEN_PAGES_MS);
            }
        }
        return characters;
    }

    private SeriesCharacterResponseDto fetchPage(HttpClient httpClient, String url) {
        HttpRequest getRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(url))
                .build();

        for (int attempt = 1; ; attempt++) {
            HttpResponse<String> response = send(httpClient, getRequest);
            int status = response.statusCode();

            if (status == HTTP_OK) {
                return objectMapper.readValue(response.body(), SeriesCharacterResponseDto.class);
            }
            if (isRetryable(status) && attempt < MAX_ATTEMPTS) {
                sleep(resolveDelayMs(response, attempt));
                continue;
            }
            throw new RuntimeException("Unexpected status " + status
                    + " while loading characters from " + url
                    + " (attempt " + attempt + " of " + MAX_ATTEMPTS + ")");
        }
    }

    private HttpResponse<String> send(HttpClient httpClient, HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RuntimeException("Can't load characters from external API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while loading characters", e);
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while loading characters", e);
        }
    }

    private boolean isRetryable(int status) {
        return status == HTTP_TOO_MANY_REQUESTS || status == HTTP_SERVICE_UNAVAILABLE;
    }

    private long resolveDelayMs(HttpResponse<String> response, int attempt) {
        long delay = response.headers()
                .firstValue("Retry-After")
                .map(this::parseRetryAfterMs)
                .orElse(OptionalLong.empty())
                .orElse(BASE_DELAY_MS << (attempt - 1));
        return Math.min(delay, MAX_DELAY_MS);
    }

    // Retry-After is either a number of seconds or an HTTP date.
    private OptionalLong parseRetryAfterMs(String value) {
        try {
            return OptionalLong.of(Long.parseLong(value.trim()) * 1_000);
        } catch (NumberFormatException ignored) {
            // fall through to the date format
        }
        try {
            Instant retryAt = ZonedDateTime
                    .parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME)
                    .toInstant();
            return OptionalLong.of(
                    Math.max(0, Duration.between(Instant.now(), retryAt).toMillis()));
        } catch (DateTimeParseException ignored) {
            return OptionalLong.empty();
        }
    }
}
