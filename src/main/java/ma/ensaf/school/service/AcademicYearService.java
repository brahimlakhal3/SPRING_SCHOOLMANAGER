package ma.ensaf.school.service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.entity.AcademicYear;
import ma.ensaf.school.exception.ResourceNotFoundException;
import ma.ensaf.school.repository.AcademicYearRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AcademicYearService {

    private final AcademicYearRepository academicYearRepository;

    public AcademicYear getCurrent() {
        return academicYearRepository.findByCurrentTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No current academic year found"));
    }
}
