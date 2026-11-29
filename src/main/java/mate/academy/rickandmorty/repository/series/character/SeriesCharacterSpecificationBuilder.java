package mate.academy.rickandmorty.repository.series.character;

import lombok.RequiredArgsConstructor;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterSearchParameters;
import mate.academy.rickandmorty.model.SeriesCharacter;
import mate.academy.rickandmorty.repository.SpecificationBuilder;
import mate.academy.rickandmorty.repository.SpecificationProviderManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class SeriesCharacterSpecificationBuilder implements SpecificationBuilder<SeriesCharacter> {
    private static final String NAME_KEY = "name";

    private final SpecificationProviderManager<SeriesCharacter>
            seriesCharacterSpecificationProviderManager;

    @Override
    public Specification<SeriesCharacter> build(SeriesCharacterSearchParameters searchParameters) {
        Specification<SeriesCharacter> spec = Specification.unrestricted();
        if (searchParameters.names() != null && searchParameters.names().length > 0) {
            spec = spec.and(seriesCharacterSpecificationProviderManager
                    .getSpecificationProvider(NAME_KEY)
                    .getSpecification(searchParameters.names()));
        }

        return spec;
    }
}
