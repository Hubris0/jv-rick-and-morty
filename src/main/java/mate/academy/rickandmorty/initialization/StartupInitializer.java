package mate.academy.rickandmorty.initialization;

import lombok.RequiredArgsConstructor;
import mate.academy.rickandmorty.service.SeriesCharacterService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartupInitializer implements CommandLineRunner {

    private final SeriesCharacterService seriesCharacterService;

    @Override
    public void run(String... args) throws Exception {
        seriesCharacterService.syncWithExternalApi();
    }
}
