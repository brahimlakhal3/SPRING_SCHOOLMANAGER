package ma.ensaf.school.service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.GradeRequest;
import ma.ensaf.school.dto.GradeResponse;
import ma.ensaf.school.dto.ModuleResponse;
import ma.ensaf.school.dto.ModuleStudentResponse;
import ma.ensaf.school.dto.TeacherRequest;
import ma.ensaf.school.dto.TeacherResponse;
import ma.ensaf.school.entity.AcademicYear;
import ma.ensaf.school.entity.Grade;
import ma.ensaf.school.entity.Module;
import ma.ensaf.school.entity.Role;
import ma.ensaf.school.entity.Student;
import ma.ensaf.school.entity.StudentStatus;
import ma.ensaf.school.entity.Teacher;
import ma.ensaf.school.entity.User;
import ma.ensaf.school.exception.BadRequestException;
import ma.ensaf.school.exception.ResourceNotFoundException;
import ma.ensaf.school.repository.GradeRepository;
import ma.ensaf.school.repository.ModuleRepository;
import ma.ensaf.school.repository.StudentRepository;
import ma.ensaf.school.repository.TeacherRepository;
import ma.ensaf.school.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearService academicYearService;
    private final PasswordEncoder passwordEncoder;

    public List<TeacherResponse> findAll() {
        return teacherRepository.findAllByOrderByUserFullNameAsc().stream()
                .map(TeacherResponse::from)
                .toList();
    }

    @Transactional
    public TeacherResponse create(TeacherRequest request) {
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
                Role.TEACHER);
        userRepository.save(user);

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setModules(resolveModules(request.moduleIds()));

        return TeacherResponse.from(teacherRepository.save(teacher));
    }

    @Transactional
    public TeacherResponse update(Long id, TeacherRequest request) {
        Teacher teacher = findTeacher(id);
        User user = teacher.getUser();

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

        teacher.setModules(resolveModules(request.moduleIds()));

        return TeacherResponse.from(teacherRepository.save(teacher));
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = findTeacher(id);

        teacher.getModules().clear();
        teacherRepository.saveAndFlush(teacher);
        teacherRepository.delete(teacher);
        teacherRepository.flush();
        userRepository.delete(teacher.getUser());
    }

    public List<ModuleResponse> getMyModules(String email) {
        Teacher teacher = findTeacherByEmail(email);

        return teacher.getModules().stream()
                .sorted(Comparator.comparingInt(Module::getYear)
                        .thenComparing(module -> module.getFiliere().getName())
                        .thenComparing(Module::getName))
                .map(ModuleResponse::from)
                .toList();
    }

    public List<ModuleStudentResponse> getModuleStudents(String email, Long moduleId) {
        Teacher teacher = findTeacherByEmail(email);
        Module module = findModule(moduleId);

        if (!isAssigned(teacher, moduleId)) {
            throw new AccessDeniedException("You can only access your own modules");
        }

        AcademicYear academicYear = academicYearService.getCurrent();
        List<Student> students = studentRepository
                .findByFiliereIdAndCurrentYearAndStatus(
                        module.getFiliere().getId(), module.getYear(), StudentStatus.ACTIVE);

        Map<Long, Double> grades = gradeRepository
                .findByModuleIdAndAcademicYearId(moduleId, academicYear.getId())
                .stream()
                .collect(Collectors.toMap(
                        grade -> grade.getStudent().getId(),
                        Grade::getValue,
                        (existing, replacement) -> replacement));

        return students.stream()
                .map(student -> new ModuleStudentResponse(
                        student.getId(),
                        student.getUser().getFullName(),
                        student.getUser().getEmail(),
                        grades.get(student.getId())))
                .sorted(Comparator.comparing(ModuleStudentResponse::fullName))
                .toList();
    }

    @Transactional
    public GradeResponse saveGrade(String email, GradeRequest request) {
        Teacher teacher = findTeacherByEmail(email);
        Module module = findModule(request.moduleId());

        if (!isAssigned(teacher, request.moduleId())) {
            throw new AccessDeniedException("You can only grade your own modules");
        }
        if (request.value() == null || request.value() < 0 || request.value() > 20) {
            throw new BadRequestException("Grade must be between 0 and 20");
        }

        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new BadRequestException("Only active students can be graded");
        }
        if (!student.getFiliere().getId().equals(module.getFiliere().getId())
                || student.getCurrentYear() != module.getYear()) {
            throw new BadRequestException("Student is not enrolled in this module");
        }

        AcademicYear academicYear = academicYearService.getCurrent();
        Grade grade = gradeRepository
                .findByStudentIdAndModuleIdAndAcademicYearId(
                        student.getId(), module.getId(), academicYear.getId())
                .orElseGet(() -> new Grade(student, module, academicYear, request.value()));

        grade.setValue(request.value());
        return GradeResponse.from(gradeRepository.save(grade));
    }

    private Set<Module> resolveModules(List<Long> moduleIds) {
        List<Long> ids = moduleIds.stream().distinct().toList();
        if (ids.isEmpty()) {
            throw new BadRequestException("Select at least one module");
        }

        List<Module> modules = moduleRepository.findAllById(ids);
        if (modules.size() != ids.size()) {
            throw new BadRequestException("One or more modules were not found");
        }
        return new HashSet<>(modules);
    }

    private boolean isAssigned(Teacher teacher, Long moduleId) {
        return teacher.getModules().stream()
                .anyMatch(module -> module.getId().equals(moduleId));
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    private Teacher findTeacherByEmail(String email) {
        return teacherRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    private Module findModule(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
