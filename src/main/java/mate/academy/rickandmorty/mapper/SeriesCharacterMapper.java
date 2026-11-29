package mate.academy.rickandmorty.mapper;

import mate.academy.rickandmorty.config.MapperConfig;
import mate.academy.rickandmorty.dto.external.SeriesCharacterResultDto;
import mate.academy.rickandmorty.dto.internal.CreateSeriesCharacterRequestDto;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterDto;
import mate.academy.rickandmorty.model.SeriesCharacter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapperConfig.class)
public interface SeriesCharacterMapper {
    SeriesCharacterDto toDto(SeriesCharacter seriesCharacter);

    SeriesCharacter toModel(CreateSeriesCharacterRequestDto createSeriesCharacterRequestDto);

    @Mapping(source = "id", target = "externalId")
    @Mapping(target = "id", ignore = true)
    SeriesCharacter toModel(SeriesCharacterResultDto seriesCharacterResultDto);
}
