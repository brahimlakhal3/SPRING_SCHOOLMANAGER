package ma.ensaf.school.controller;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.ApiResponse;
import ma.ensaf.school.dto.FiliereResponse;
import ma.ensaf.school.dto.ModuleResponse;
import ma.ensaf.school.service.FiliereService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/filieres")
@RequiredArgsConstructor
public class AdminFiliereController {

    private final FiliereService filiereService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FiliereResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(
                filiereService.findAll(), "Filières retrieved"));
    }

    @GetMapping("/{id}/modules")
    public ResponseEntity<ApiResponse<List<ModuleResponse>>> findModules(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                filiereService.findModules(id), "Modules retrieved"));
    }
}
