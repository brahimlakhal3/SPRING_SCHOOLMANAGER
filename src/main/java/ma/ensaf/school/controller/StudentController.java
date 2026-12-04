package ma.ensaf.school.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.ApiResponse;
import ma.ensaf.school.dto.StudentGradesResponse;
import ma.ensaf.school.dto.StudentProfileResponse;
import ma.ensaf.school.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> me(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getProfile(authentication.getName()), "Profile retrieved"));
    }

    @GetMapping("/grades")
    public ResponseEntity<ApiResponse<StudentGradesResponse>> grades(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getGrades(authentication.getName()), "Grades retrieved"));
    }
}
