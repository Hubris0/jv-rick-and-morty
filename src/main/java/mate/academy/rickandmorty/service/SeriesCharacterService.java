package mate.academy.rickandmorty.service;

import java.util.List;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterDto;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterSearchParameters;

public interface SeriesCharacterService {
    void syncWithExternalApi();

    SeriesCharacterDto findRandom();

    List<SeriesCharacterDto> search(SeriesCharacterSearchParameters params);
}
