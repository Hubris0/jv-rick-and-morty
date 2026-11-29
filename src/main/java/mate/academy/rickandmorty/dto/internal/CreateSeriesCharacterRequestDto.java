package mate.academy.rickandmorty.dto.internal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSeriesCharacterRequestDto {
    @Min(0)
    @NotNull
    private Long externalId;

    @NotBlank
    private String name;

    @NotBlank
    private String status;

    @NotBlank
    private String gender;
}
