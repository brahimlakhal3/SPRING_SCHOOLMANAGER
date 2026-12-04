package ma.ensaf.school.dto;

import ma.ensaf.school.entity.Module;

public record ModuleResponse(
        Long id,
        String name,
        int year,
        Long filiereId,
        String filiereName
) {

    public static ModuleResponse from(Module module) {
        return new ModuleResponse(
                module.getId(),
                module.getName(),
                module.getYear(),
                module.getFiliere().getId(),
                module.getFiliere().getName());
    }
}
