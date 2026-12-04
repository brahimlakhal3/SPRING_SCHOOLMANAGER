package ma.ensaf.school.dto;

import ma.ensaf.school.entity.Filiere;

public record FiliereResponse(Long id, String name) {

    public static FiliereResponse from(Filiere filiere) {
        return new FiliereResponse(filiere.getId(), filiere.getName());
    }
}
