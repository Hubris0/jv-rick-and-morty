package mate.academy.rickandmorty.service.impl;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterDto;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterSearchParameters;
import mate.academy.rickandmorty.exception.EntityNotFoundException;
import mate.academy.rickandmorty.mapper.SeriesCharacterMapper;
import mate.academy.rickandmorty.model.SeriesCharacter;
import mate.academy.rickandmorty.repository.series.character.SeriesCharacterRepository;
import mate.academy.rickandmorty.repository.series.character.SeriesCharacterSpecificationBuilder;
import mate.academy.rickandmorty.service.SeriesCharacterClient;
import mate.academy.rickandmorty.service.SeriesCharacterService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class SeriesCharacterServiceImpl implements SeriesCharacterService {

    private final SeriesCharacterRepository seriesCharacterRepository;
    private final SeriesCharacterMapper seriesCharacterMapper;
    private final SeriesCharacterSpecificationBuilder seriesCharacterSpecificationBuilder;
    private final SeriesCharacterClient seriesCharacterClient;

    @Override
    public void syncWithExternalApi() {
        if (seriesCharacterRepository.count() > 0) {
            return;
        }
        List<SeriesCharacter> characters = seriesCharacterClient.getSeriesCharacterList()
                .stream()
                .map(seriesCharacterMapper::toModel)
                .toList();
        seriesCharacterRepository.saveAll(characters);
    }

    @Override
    public SeriesCharacterDto findRandom() {
        long count = seriesCharacterRepository.count();
        if (count == 0) {
            throw new EntityNotFoundException(
                    "Can't find any character from Rick and Morty series");
        }

        int index = ThreadLocalRandom.current().nextInt((int) count);
        SeriesCharacter seriesCharacter = seriesCharacterRepository
                .findAll(PageRequest.of(index, 1))
                .stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find any character from Rick and Morty series"));
        return seriesCharacterMapper.toDto(seriesCharacter);
    }

    @Override
    public List<SeriesCharacterDto> search(SeriesCharacterSearchParameters params) {
        Specification<SeriesCharacter> seriesCharacterSpecification =
                seriesCharacterSpecificationBuilder.build(params);
        return seriesCharacterRepository.findAll(seriesCharacterSpecification)
                .stream()
                .map(seriesCharacterMapper::toDto)
                .toList();
    }
}
