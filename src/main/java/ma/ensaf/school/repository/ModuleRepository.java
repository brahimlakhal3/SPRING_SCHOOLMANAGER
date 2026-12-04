package ma.ensaf.school.repository;

import ma.ensaf.school.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleRepository extends JpaRepository<Module, Long> {

    List<Module> findByFiliereIdOrderByYearAscNameAsc(Long filiereId);

    List<Module> findByFiliereIdAndYearOrderByNameAsc(Long filiereId, int year);
}
