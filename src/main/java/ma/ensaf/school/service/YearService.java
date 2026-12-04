package ma.ensaf.school.service;

import lombok.RequiredArgsConstructor;
import ma.ensaf.school.dto.YearReviewItem;
import ma.ensaf.school.dto.YearReviewResponse;
import ma.ensaf.school.dto.YearStartResponse;
import ma.ensaf.school.entity.AcademicYear;
import ma.ensaf.school.entity.Grade;
import ma.ensaf.school.entity.Module;
import ma.ensaf.school.entity.Student;
import ma.ensaf.school.entity.StudentStatus;
import ma.ensaf.school.exception.BadRequestException;
import ma.ensaf.school.exception.ResourceNotFoundException;
import ma.ensaf.school.repository.AcademicYearRepository;
import ma.ensaf.school.repository.GradeRepository;
import ma.ensaf.school.repository.ModuleRepository;
import ma.ensaf.school.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class YearService {

    private final StudentRepository studentRepository;
    private final ModuleRepository moduleRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearRepository academicYearRepository;
    private final AcademicYearService academicYearService;

    public YearReviewResponse review() {
        AcademicYear academicYear = academicYearService.getCurrent();
        List<Student> students = studentRepository
                .findByStatusOrderByUserFullNameAsc(StudentStatus.ACTIVE);

        Map<String, List<Module>> modulesByFiliereAndYear = moduleRepository.findAll().stream()
                .collect(Collectors.groupingBy(module ->
                        key(module.getFiliere().getId(), module.getYear())));

        Map<Long, List<Grade>> gradesByStudent = gradeRepository
                .findByAcademicYearId(academicYear.getId()).stream()
                .collect(Collectors.groupingBy(grade -> grade.getStudent().getId()));

        List<YearReviewItem> items = students.stream()
                .map(student -> buildItem(
                        student,
                        modulesByFiliereAndYear,
                        gradesByStudent.getOrDefault(student.getId(), List.of())))
                .sorted(Comparator.comparing(YearReviewItem::filiereName)
                        .thenComparing(YearReviewItem::fullName))
                .toList();

        return new YearReviewResponse(academicYear.getLabel(), items);
    }

    @Transactional
    public YearReviewItem forcePass(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new BadRequestException("Only active students can be force-passed");
        }

        YearReviewItem current = review().students().stream()
                .filter(item -> item.studentId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if ("PASSED".equals(current.result())) {
            throw new BadRequestException("Student has already passed");
        }

        student.setForcedPass(true);
        studentRepository.save(student);

        return review().students().stream()
                .filter(item -> item.studentId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    @Transactional
    public YearStartResponse startNewYear() {
        AcademicYear currentYear = academicYearService.getCurrent();
        String nextLabel = nextLabel(currentYear.getLabel());

        if (academicYearRepository.existsByLabel(nextLabel)) {
            throw new BadRequestException("Academic year " + nextLabel + " already exists");
        }

        Map<Long, YearReviewItem> items = review().students().stream()
                .collect(Collectors.toMap(YearReviewItem::studentId, Function.identity()));

        List<Student> students = studentRepository
                .findByStatusOrderByUserFullNameAsc(StudentStatus.ACTIVE);

        int promoted = 0;
        int repeated = 0;
        int graduated = 0;

        for (Student student : students) {
            YearReviewItem item = items.get(student.getId());
            boolean passed = item != null && "PASSED".equals(item.result());

            if (passed) {
                if (student.getCurrentYear() >= 5) {
                    student.setStatus(StudentStatus.GRADUATED);
                    graduated++;
                } else {
                    student.setCurrentYear(student.getCurrentYear() + 1);
                    promoted++;
                }
            } else {
                repeated++;
            }

            student.setForcedPass(false);
            studentRepository.save(student);
        }

        currentYear.setCurrent(false);
        academicYearRepository.save(currentYear);
        academicYearRepository.save(new AcademicYear(nextLabel, true));

        return new YearStartResponse(
                currentYear.getLabel(), nextLabel, promoted, repeated, graduated);
    }

    private YearReviewItem buildItem(
            Student student,
            Map<String, List<Module>> modulesByFiliereAndYear,
            List<Grade> grades) {

        List<Module> modules = modulesByFiliereAndYear.getOrDefault(
                key(student.getFiliere().getId(), student.getCurrentYear()), List.of());

        Map<Long, Double> gradeValues = grades.stream()
                .filter(grade -> modules.stream()
                        .anyMatch(module -> module.getId().equals(grade.getModule().getId())))
                .collect(Collectors.toMap(
                        grade -> grade.getModule().getId(),
                        Grade::getValue,
                        (existing, replacement) -> replacement));

        Double average = GradeCalculator.average(modules, gradeValues);
        boolean automaticPass = GradeCalculator.allGraded(modules, gradeValues)
                && average != null
                && average >= 10.0;

        String result = automaticPass || student.isForcedPass() ? "PASSED" : "FAILED";

        return new YearReviewItem(
                student.getId(),
                student.getUser().getFullName(),
                student.getFiliere().getName(),
                student.getCurrentYear(),
                average,
                gradeValues.size(),
                result,
                student.isForcedPass());
    }

    private String key(Long filiereId, int year) {
        return filiereId + "-" + year;
    }

    private String nextLabel(String label) {
        String[] parts = label.split("/");
        if (parts.length != 2) {
            throw new BadRequestException("Invalid academic year label: " + label);
        }

        try {
            int first = Integer.parseInt(parts[0].trim());
            int second = Integer.parseInt(parts[1].trim());
            return (first + 1) + "/" + (second + 1);
        } catch (NumberFormatException exception) {
            throw new BadRequestException("Invalid academic year label: " + label);
        }
    }
}
