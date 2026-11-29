package mate.academy.rickandmorty.service.impl;

import java.util.List;
import java.util.Random;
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
        int bound = (int) seriesCharacterRepository.count();
        Random rand = new Random();
        long randLong = rand.nextInt(1, bound);
        SeriesCharacter seriesCharacter = seriesCharacterRepository
                .findById(randLong)
                .orElseThrow(() ->
                        new EntityNotFoundException(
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
