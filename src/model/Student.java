package model;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;

public class Student {
    private final String id;
    private final String prefix;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;
    private final String school;
    private final String email;
    private final Set<String> registeredSubjectIds;
    private final Map<String, String> completedGrades;

    public Student(String id, String prefix, String first, String last, LocalDate birthDate,
            String school, String email, Set<String> registered, Map<String, String> completed) {
        this.id = id;
        this.prefix = prefix;
        this.firstName = first;
        this.lastName = last;
        this.birthDate = birthDate;
        this.school = school;
        this.email = email;
        this.registeredSubjectIds = new HashSet<>(registered);
        this.completedGrades = new HashMap<>(completed);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return prefix + firstName + " " + lastName;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public java.time.LocalDate getBirthDate() {
        return birthDate;
    }

    public String getSchool() {
        return school;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public Set<String> getRegisteredSubjectIds() {
        return Collections.unmodifiableSet(registeredSubjectIds);
    }

    public Map<String, String> getCompletedGrades() {
        return Collections.unmodifiableMap(completedGrades);
    }

    public boolean hasCompletedWithGrade(String subjectId) {
        return completedGrades.containsKey(subjectId);
    }

    public void addCompletedGrade(String subjectId, String grade) {
        if (subjectId == null || subjectId.isBlank())
            return;
        completedGrades.put(subjectId, grade);
    }

    public void register(String subjectId) {
        registeredSubjectIds.add(subjectId);
    }

    public void unregister(String subjectId) {
        if (subjectId == null || subjectId.isBlank())
            return;
        registeredSubjectIds.remove(subjectId);
    }

    public void setGrade(String subjectId, String grade) {
        if (subjectId == null || subjectId.isBlank())
            return;
        if (grade == null || grade.isBlank()) {
            completedGrades.remove(subjectId); // ลบเกรดถ้าใส่ว่าง
        } else {
            completedGrades.put(subjectId.trim(), grade.trim()); // อัปเดต/เพิ่มเกรด
        }
    }
}
