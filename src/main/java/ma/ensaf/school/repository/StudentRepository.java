package ma.ensaf.school.repository;

import ma.ensaf.school.entity.Student;
import ma.ensaf.school.entity.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findAllByOrderByUserFullNameAsc();

    Optional<Student> findByUserEmailIgnoreCase(String email);

    List<Student> findByStatusOrderByUserFullNameAsc(StudentStatus status);

    List<Student> findByFiliereIdAndCurrentYearAndStatus(Long filiereId, int currentYear, StudentStatus status);
}
