package ma.ensaf.school.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.ensaf.school.entity.AcademicYear;
import ma.ensaf.school.entity.Filiere;
import ma.ensaf.school.entity.Module;
import ma.ensaf.school.entity.Role;
import ma.ensaf.school.entity.User;
import ma.ensaf.school.repository.AcademicYearRepository;
import ma.ensaf.school.repository.FiliereRepository;
import ma.ensaf.school.repository.ModuleRepository;
import ma.ensaf.school.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final FiliereRepository filiereRepository;
    private final ModuleRepository moduleRepository;
    private final AcademicYearRepository academicYearRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (filiereRepository.count() == 0) {
            seedFilieresAndModules();
        }

        if (academicYearRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            int startYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
            academicYearRepository.save(
                    new AcademicYear(startYear + "/" + (startYear + 1), true));
            log.info("Seeded academic year {}/{}", startYear, startYear + 1);
        }

        if (userRepository.findByEmailIgnoreCase("admin@school.ma").isEmpty()) {
            userRepository.save(new User(
                    "admin@school.ma",
                    passwordEncoder.encode("admin123"),
                    "Admin ENSA",
                    Role.ADMIN));
            log.info("Seeded default admin admin@school.ma");
        }
    }

    private void seedFilieresAndModules() {
        Filiere informatique = filiereRepository.save(new Filiere("Génie Informatique"));
        Filiere industriel = filiereRepository.save(new Filiere("Génie Industriel"));
        Filiere electrique = filiereRepository.save(new Filiere("Génie Électrique"));

        seedModules(informatique, List.of(
                List.of("Algorithmique et Programmation", "Mathématiques pour l'Ingénieur",
                        "Architecture des Ordinateurs", "Communication et Langues"),
                List.of("Programmation Orientée Objet", "Bases de Données",
                        "Systèmes d'Exploitation", "Probabilités et Statistiques"),
                List.of("Génie Logiciel", "Réseaux Informatiques",
                        "Développement Web", "Analyse Numérique"),
                List.of("Intelligence Artificielle", "Sécurité Informatique",
                        "Cloud Computing", "Compilation"),
                List.of("Big Data", "DevOps et Architecture Logicielle",
                        "Entrepreneuriat et Innovation", "Projet de Fin d'Études")));

        seedModules(industriel, List.of(
                List.of("Mathématiques pour l'Ingénieur", "Mécanique du Point",
                        "Dessin Technique", "Communication et Langues"),
                List.of("Probabilités et Statistiques", "Résistance des Matériaux",
                        "Thermodynamique", "Gestion de Production"),
                List.of("Recherche Opérationnelle", "Automatique",
                        "Fabrication Mécanique", "Qualité et Maintenance"),
                List.of("Supply Chain Management", "Robotique Industrielle",
                        "Lean Manufacturing", "Simulation des Systèmes"),
                List.of("Management de Projet", "Industrie 4.0",
                        "Entrepreneuriat et Innovation", "Projet de Fin d'Études")));

        seedModules(electrique, List.of(
                List.of("Mathématiques pour l'Ingénieur", "Électricité Générale",
                        "Électronique Analogique", "Communication et Langues"),
                List.of("Électromagnétisme", "Automatique",
                        "Machines Électriques", "Probabilités et Statistiques"),
                List.of("Électronique de Puissance", "Réseaux Électriques",
                        "Commande des Systèmes", "Instrumentation"),
                List.of("Énergies Renouvelables", "Systèmes Embarqués",
                        "Automatisation Industrielle", "Traitement du Signal"),
                List.of("Smart Grids", "Management de Projet",
                        "Entrepreneuriat et Innovation", "Projet de Fin d'Études")));

        log.info("Seeded 3 filières and 60 modules");
    }

    private void seedModules(Filiere filiere, List<List<String>> modulesByYear) {
        for (int year = 1; year <= modulesByYear.size(); year++) {
            for (String name : modulesByYear.get(year - 1)) {
                moduleRepository.save(new Module(name, year, filiere));
            }
        }
    }
}
