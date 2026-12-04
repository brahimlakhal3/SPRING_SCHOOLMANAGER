package ma.ensaf.school.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.ApiResponse;
import ma.ensaf.school.dto.YearReviewItem;
import ma.ensaf.school.dto.YearReviewResponse;
import ma.ensaf.school.dto.YearStartResponse;
import ma.ensaf.school.service.YearService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/year")
@RequiredArgsConstructor
public class AdminYearController {

    private final YearService yearService;

    @GetMapping("/review")
    public ResponseEntity<ApiResponse<YearReviewResponse>> review() {
        return ResponseEntity.ok(ApiResponse.ok(
                yearService.review(), "Year review retrieved"));
    }

    @PostMapping("/force-pass/{studentId}")
    public ResponseEntity<ApiResponse<YearReviewItem>> forcePass(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(
                yearService.forcePass(studentId), "Student marked as passed"));
    }

    @PostMapping("/start-new")
    public ResponseEntity<ApiResponse<YearStartResponse>> startNewYear() {
        return ResponseEntity.ok(ApiResponse.ok(
                yearService.startNewYear(), "New academic year started"));
    }
}
