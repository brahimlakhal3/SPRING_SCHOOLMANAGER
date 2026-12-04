package ma.ensaf.school.dto;

import ma.ensaf.school.entity.Module;
import ma.ensaf.school.entity.Teacher;

import java.util.Comparator;
import java.util.List;

public record TeacherResponse(
        Long id,
        String fullName,
        String email,
        List<ModuleResponse> modules
) {

    public static TeacherResponse from(Teacher teacher) {
        List<ModuleResponse> modules = teacher.getModules().stream()
                .sorted(Comparator.comparingInt(Module::getYear)
                        .thenComparing(module -> module.getFiliere().getName())
                        .thenComparing(Module::getName))
                .map(ModuleResponse::from)
                .toList();

        return new TeacherResponse(
                teacher.getId(),
                teacher.getUser().getFullName(),
                teacher.getUser().getEmail(),
                modules);
    }
}
