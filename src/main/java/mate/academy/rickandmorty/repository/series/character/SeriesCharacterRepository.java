package mate.academy.rickandmorty.repository.series.character;

import mate.academy.rickandmorty.model.SeriesCharacter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SeriesCharacterRepository extends JpaRepository<SeriesCharacter, Long>,
        JpaSpecificationExecutor<SeriesCharacter> {
}
