package ma.ensaf.school.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.ApiResponse;
import ma.ensaf.school.dto.GradeRequest;
import ma.ensaf.school.dto.GradeResponse;
import ma.ensaf.school.dto.ModuleResponse;
import ma.ensaf.school.dto.ModuleStudentResponse;
import ma.ensaf.school.service.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping("/modules")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> myModules(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(
                teacherService.getMyModules(authentication.getName()), "Modules retrieved"));
    }

    @GetMapping("/modules/{id}/students")
    public ResponseEntity<ApiResponse<List<ModuleStudentResponse>>> moduleStudents(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(
                teacherService.getModuleStudents(authentication.getName(), id),
                "Students retrieved"));
    }

    @PutMapping("/grades")
    public ResponseEntity<ApiResponse<GradeResponse>> saveGrade(
            @Valid @RequestBody GradeRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(
                teacherService.saveGrade(authentication.getName(), request),
                "Grade saved"));
    }
}
