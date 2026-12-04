package ma.ensaf.school.repository;

import ma.ensaf.school.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    Optional<Grade> findByStudentIdAndModuleIdAndAcademicYearId(
            Long studentId, Long moduleId, Long academicYearId);

    List<Grade> findByStudentIdAndAcademicYearId(Long studentId, Long academicYearId);

    List<Grade> findByModuleIdAndAcademicYearId(Long moduleId, Long academicYearId);

    List<Grade> findByAcademicYearId(Long academicYearId);

    Optional<Grade> findFirstByStudentIdOrderByAcademicYearIdDesc(Long studentId);

    void deleteByStudentId(Long studentId);
}
