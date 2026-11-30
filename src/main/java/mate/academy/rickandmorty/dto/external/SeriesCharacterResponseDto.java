package mate.academy.rickandmorty.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SeriesCharacterResponseDto {

    private SeriesCharacterInfoDto info;
    private List<SeriesCharacterResultDto> results;
}
