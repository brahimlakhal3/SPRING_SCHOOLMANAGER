package ma.ensaf.school.service;

import ma.ensaf.school.entity.Module;

import java.util.List;
import java.util.Map;

public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static Double average(List<Module> modules, Map<Long, Double> grades) {
        double sum = 0;
        int count = 0;

        for (Module module : modules) {
            Double value = grades.get(module.getId());
            if (value != null) {
                sum += value;
                count++;
            }
        }

        return count == 0 ? null : round2(sum / count);
    }

    public static boolean allGraded(List<Module> modules, Map<Long, Double> grades) {
        return !modules.isEmpty()
                && modules.stream().allMatch(module -> grades.get(module.getId()) != null);
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
