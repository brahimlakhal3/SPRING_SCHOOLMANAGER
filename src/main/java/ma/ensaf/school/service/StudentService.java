package ma.ensaf.school.service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.StudentGradesResponse;
import ma.ensaf.school.dto.StudentModuleGradeResponse;
import ma.ensaf.school.dto.StudentProfileResponse;
import ma.ensaf.school.dto.StudentRequest;
import ma.ensaf.school.dto.StudentResponse;
import ma.ensaf.school.entity.AcademicYear;
import ma.ensaf.school.entity.Filiere;
import ma.ensaf.school.entity.Grade;
import ma.ensaf.school.entity.Module;
import ma.ensaf.school.entity.Role;
import ma.ensaf.school.entity.Student;
import ma.ensaf.school.entity.StudentStatus;
import ma.ensaf.school.entity.User;
import ma.ensaf.school.exception.BadRequestException;
import ma.ensaf.school.exception.ResourceNotFoundException;
import ma.ensaf.school.repository.FiliereRepository;
import ma.ensaf.school.repository.GradeRepository;
import ma.ensaf.school.repository.ModuleRepository;
import ma.ensaf.school.repository.StudentRepository;
import ma.ensaf.school.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final FiliereRepository filiereRepository;
    private final ModuleRepository moduleRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearService academicYearService;
    private final PasswordEncoder passwordEncoder;

    public List<StudentResponse> findAll() {
        return studentRepository.findAllByOrderByUserFullNameAsc().stream()
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new BadRequestException("Password is required");
        }

        String email = normalize(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email already in use");
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                Role.STUDENT);
        userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setFiliere(findFiliere(request.filiereId()));
        student.setCurrentYear(1);
        student.setStatus(StudentStatus.ACTIVE);
        student.setForcedPass(false);

        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudent(id);
        User user = student.getUser();

        String email = normalize(request.email());
        if (!user.getEmail().equalsIgnoreCase(email)
                && userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email already in use");
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        userRepository.save(user);

        student.setFiliere(findFiliere(request.filiereId()));

        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        Student student = findStudent(id);

        gradeRepository.deleteByStudentId(id);
        gradeRepository.flush();
        studentRepository.delete(student);
        studentRepository.flush();
        userRepository.delete(student.getUser());
    }

    public StudentProfileResponse getProfile(String email) {
        return StudentProfileResponse.from(findStudentByEmail(email));
    }

    public StudentGradesResponse getGrades(String email) {
        Student student = findStudentByEmail(email);
        AcademicYear currentYear = academicYearService.getCurrent();
        AcademicYear gradeYear = currentYear;

        // A graduated student sees the grades of the academic year they finished.
        if (student.getStatus() == StudentStatus.GRADUATED) {
            gradeYear = gradeRepository.findFirstByStudentIdOrderByAcademicYearIdDesc(student.getId())
                    .map(Grade::getAcademicYear)
                    .orElse(currentYear);
        }

        List<Module> modules = moduleRepository.findByFiliereIdAndYearOrderByNameAsc(
                student.getFiliere().getId(), student.getCurrentYear());

        Map<Long, Double> grades = gradeRepository
                .findByStudentIdAndAcademicYearId(student.getId(), gradeYear.getId())
                .stream()
                .collect(Collectors.toMap(
                        grade -> grade.getModule().getId(),
                        Grade::getValue,
                        (existing, replacement) -> replacement));

        List<StudentModuleGradeResponse> moduleGrades = modules.stream()
                .map(module -> new StudentModuleGradeResponse(
                        module.getId(),
                        module.getName(),
                        module.getYear(),
                        grades.get(module.getId())))
                .toList();

        return new StudentGradesResponse(
                student.getId(),
                student.getUser().getFullName(),
                student.getFiliere().getName(),
                student.getCurrentYear(),
                student.getStatus().name(),
                gradeYear.getLabel(),
                moduleGrades,
                GradeCalculator.average(modules, grades));
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    private Student findStudentByEmail(String email) {
        return studentRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    private Filiere findFiliere(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filière not found"));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
