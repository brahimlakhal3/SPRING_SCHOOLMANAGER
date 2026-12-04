package ma.ensaf.school.service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.FiliereResponse;
import ma.ensaf.school.dto.ModuleResponse;
import ma.ensaf.school.entity.Filiere;
import ma.ensaf.school.exception.ResourceNotFoundException;
import ma.ensaf.school.repository.FiliereRepository;
import ma.ensaf.school.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FiliereService {

    private final FiliereRepository filiereRepository;
    private final ModuleRepository moduleRepository;

    public List<FiliereResponse> findAll() {
        return filiereRepository.findAllByOrderByNameAsc().stream()
                .map(FiliereResponse::from)
                .toList();
    }

    public List<ModuleResponse> findModules(Long filiereId) {
        Filiere filiere = filiereRepository.findById(filiereId)
                .orElseThrow(() -> new ResourceNotFoundException("Filière not found"));

        return moduleRepository.findByFiliereIdOrderByYearAscNameAsc(filiere.getId()).stream()
                .map(ModuleResponse::from)
                .toList();
    }
}
