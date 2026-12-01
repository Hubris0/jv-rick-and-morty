package mate.academy.rickandmorty.initialization;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mate.academy.rickandmorty.service.SeriesCharacterService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.startup-sync.enabled",
        havingValue = "true",
        matchIfMissing = true)
public class StartupInitializer implements CommandLineRunner {

    private final SeriesCharacterService seriesCharacterService;

    @Override
    public void run(String... args) {
        try {
            seriesCharacterService.syncWithExternalApi();
        } catch (RuntimeException e) {
            // A failed import must not stop the application; it is retried on the next launch
            // because the sync is skipped only when the table already has rows.
            log.error("Initial import of characters failed; starting without it", e);
        }
    }
}
