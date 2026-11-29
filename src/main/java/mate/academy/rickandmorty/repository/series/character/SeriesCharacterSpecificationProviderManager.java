package mate.academy.rickandmorty.repository.series.character;

import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.rickandmorty.exception.SpecificationNotFoundException;
import mate.academy.rickandmorty.model.SeriesCharacter;
import mate.academy.rickandmorty.repository.SpecificationProvider;
import mate.academy.rickandmorty.repository.SpecificationProviderManager;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SeriesCharacterSpecificationProviderManager
        implements SpecificationProviderManager<SeriesCharacter> {

    private final List<SpecificationProvider<SeriesCharacter>>
            seriesCharacterSpecificationProviders;

    @Override
    public SpecificationProvider<SeriesCharacter> getSpecificationProvider(String key) {
        if (key == null) {
            throw new IllegalArgumentException("Specification key cannot be null");
        }
        return seriesCharacterSpecificationProviders.stream()
                .filter(b -> b.getKey().equals(key))
                .findFirst()
                .orElseThrow(() -> new SpecificationNotFoundException(
                        "Can't find correct specification provider for key " + key));
    }
}
