package mate.academy.rickandmorty.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterDto;
import mate.academy.rickandmorty.dto.internal.SeriesCharacterSearchParameters;
import mate.academy.rickandmorty.service.SeriesCharacterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Series character management",
        description = "Endpoints for managing Rick and Morty characters")
@RequiredArgsConstructor
@RestController
@RequestMapping("/characters")
public class SeriesCharacterController {

    private final SeriesCharacterService seriesCharacterService;

    @GetMapping("/random")
    @Operation(summary = "Get random series character",
            description = "Get a random character from Rick and Morty")
    public SeriesCharacterDto getRandomSeriesCharacter() {
        return seriesCharacterService.findRandom();
    }

    @GetMapping("/name")
    @Operation(summary = "Search a series character by a name",
            description = "Search a list of Rick and Morty characters"
                    + " that names match provided parameters")
    public List<SeriesCharacterDto> search(SeriesCharacterSearchParameters searchParameters) {
        return seriesCharacterService.search(searchParameters);
    }
}
