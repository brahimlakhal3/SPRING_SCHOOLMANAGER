package ma.ensaf.school.repository;

import ma.ensaf.school.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {

    Optional<AcademicYear> findByCurrentTrue();

    boolean existsByLabel(String label);
}
