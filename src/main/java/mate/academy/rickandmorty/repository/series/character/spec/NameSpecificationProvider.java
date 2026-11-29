package mate.academy.rickandmorty.repository.series.character.spec;

import jakarta.persistence.criteria.Predicate;
import java.util.Arrays;
import mate.academy.rickandmorty.model.SeriesCharacter;
import mate.academy.rickandmorty.repository.SpecificationProvider;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class NameSpecificationProvider implements SpecificationProvider<SeriesCharacter> {
    public static final String KEY = "name";

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public Specification<SeriesCharacter> getSpecification(String[] params) {
        String key = "name";
        return (root, query, criteriaBuilder)
                -> {
            Predicate[] predicates = Arrays.stream(params)
                    .map(param -> criteriaBuilder.like(
                            criteriaBuilder.lower(root.get(KEY)),
                            "%" + param.toLowerCase() + "%"
                    ))
                    .toArray(Predicate[]::new);
            return criteriaBuilder.or(predicates);
        };
    }
}
