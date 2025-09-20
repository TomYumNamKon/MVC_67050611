package view.dto;

import java.util.Map;
import java.util.Set;

public class StudentDto {
    public final String id;
    public final String prefix;
    public final String firstName;
    public final String lastName;
    public final int age;
    public final String school;
    public final String email;
    public final Set<String> registeredSubjectIds;
    public final Map<String, String> completedGrades;

    public StudentDto(String id, String prefix, String firstName, String lastName, int age, String school, String email,
            Set<String> registeredSubjectIds, Map<String, String> completedGrades) {
        this.id = id;
        this.prefix = prefix;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.school = school;
        this.email = email;
        this.registeredSubjectIds = registeredSubjectIds;
        this.completedGrades = completedGrades;
    }

    public String getFullName() {
        return prefix + firstName + " " + lastName;
    }
}
