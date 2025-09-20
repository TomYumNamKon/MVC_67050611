package model;

import java.time.LocalDate;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class DataStore {
    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Subject> subjects = new HashMap<>();

    public DataStore() {
        seedSubjects(); // วิชาตัวอย่าง
        seedStudents(); // โหลดจาก CSV หรือใช้ mock
    }

    // ---------- Subjects ----------
    private void seedSubjects() {
        // Try load subjects from CSV first. If not present, fall back to hardcoded
        // subjects.
        loadSubjectsFromCSV("/subjects.csv");
        // if (!loadSubjectsFromCSV("/subjects.csv")) {
        // add(new Subject("90690001", "GE English I", 3, "T.Alice", null, 50, 10));
        // add(new Subject("90690002", "GE English II", 3, "T.Alice", "90690001", 50,
        // 5));
        // add(new Subject("05500001", "Intro Programming", 3, "Dr.Bob", null, 80, 60));
        // add(new Subject("05500002", "OOP", 3, "Dr.Bob", "05500001", 60, 55));
        // add(new Subject("05500003", "Discrete Math", 3, "Dr.Chan", null, 60, 40));
        // add(new Subject("05500004", "Web Dev", 3, "Dr.Dee", "05500002", 30, 25));
        // add(new Subject("05500005", "Data Structures", 3, "Dr.Eve", "05500002", 40,
        // 35));
        // add(new Subject("05500006", "Computer Networks", 3, "Dr.Fo", null, -1, 70));
        // add(new Subject("05500007", "Database Systems", 3, "Dr.Gin", "05500002", 45,
        // 44));
        // add(new Subject("05500008", "Human-Computer Interaction", 3, "Dr.Hue", null,
        // 35, 10));
        // add(new Subject("90690003", "GE Art Appreciation", 2, "T.Ivy", null, 25,
        // 24));
        // }
    }

    private void add(Subject s) {
        subjects.put(s.getId(), s);
    }

    // ---------- Students (CSV) ----------
    private void seedStudents() {
        if (!loadStudentsFromCSV("/students.csv")) {
            // fallback mock 10 คน
            for (int i = 0; i < 10; i++) {
                String id = "69" + String.format("%06d", i + 1);
                Set<String> reg = new HashSet<>();
                Map<String, String> done = new HashMap<>();
                if (i % 2 == 0) {
                    done.put("90690001", "P");
                    done.put("05500001", "P");
                }
                if (i % 3 == 0) {
                    done.put("05500002", "P");
                }
                LocalDate dob = LocalDate.now().minusYears(16).minusDays(i);
                Student s = new Student(id, "ดช.", "เด็ก" + (i + 1), "ทดลอง", dob, "โรงเรียนตัวอย่าง",
                        "student" + (i + 1) + "@mail.com", reg, done);
                students.put(id, s);
            }
        }
    }

    // ---------- Subjects (CSV) ----------
    private boolean loadSubjectsFromCSV(String resourcePath) {
        InputStream in = resolveSubjectsInputStream(resourcePath);
        if (in == null)
            return false;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line = br.readLine(); // header
            while ((line = br.readLine()) != null) {
                String[] t = line.split(",", -1);
                if (t.length < 6)
                    continue;
                String id = t[0].trim();
                String name = t[1].trim();
                int credit = Integer.parseInt(t[2].trim());
                String teacher = t[3].trim();
                String pre = t[4].trim();
                String preId = pre.isEmpty() ? null : pre;
                int maxSeats = Integer.parseInt(t[5].trim());
                int enrolled = 0;
                if (t.length >= 7 && !t[6].trim().isEmpty()) {
                    enrolled = Integer.parseInt(t[6].trim());
                }
                add(new Subject(id, name, credit, teacher, preId, maxSeats, enrolled));
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private InputStream resolveSubjectsInputStream(String resourcePath) {
        // Reuse students resolver behavior by checking same env/sysprop and fallbacks
        String sysProp = System.getProperty("students.csv.path");
        if (sysProp != null && !sysProp.isBlank()) {
            File f = new File(sysProp.replaceAll("students.csv$", "subjects.csv"));
            if (f.exists() && f.isFile()) {
                try {
                    return new FileInputStream(f);
                } catch (FileNotFoundException e) {
                }
            }
        }
        String env = System.getenv("STUDENTS_CSV");
        if (env != null && !env.isBlank()) {
            File f = new File(env.replaceAll("students.csv$", "subjects.csv"));
            if (f.exists() && f.isFile()) {
                try {
                    return new FileInputStream(f);
                } catch (FileNotFoundException e) {
                }
            }
        }
        // classpath
        InputStream in = getClass().getResourceAsStream(resourcePath);
        if (in == null) {
            String name = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
            in = Thread.currentThread().getContextClassLoader().getResourceAsStream(name);
        }
        if (in != null)
            return in;

        // filesystem fallbacks
        String[] fallbacks = new String[] { "src/main/resources/subjects.csv", "src/resources/subjects.csv",
                "resources/subjects.csv", "subjects.csv" };
        for (String p : fallbacks) {
            File f = new File(p);
            if (f.exists() && f.isFile()) {
                try {
                    return new FileInputStream(f);
                } catch (FileNotFoundException e) {
                }
            }
        }
        return null;
    }

    private boolean loadStudentsFromCSV(String resourcePath) {
        InputStream in = resolveStudentsInputStream(resourcePath);
        if (in == null)
            return false;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line = br.readLine(); // header
            while ((line = br.readLine()) != null) {
                String[] t = line.split(",", -1);
                if (t.length < 7)
                    continue;
                String id = t[0].trim();
                String prefix = t[1].trim();
                String first = t[2].trim();
                String last = t[3].trim();
                LocalDate dob = LocalDate.parse(t[4].trim());
                String school = t[5].trim();
                String email = t[6].trim();
                Map<String, String> done = new HashMap<>();
                Set<String> reg = new HashSet<>();
                if (t.length >= 8) {
                    String field = t[7] == null ? "" : stripQuotes(t[7].trim());
                    if (!field.isEmpty())
                        for (String s : field.split(";"))
                            if (!s.isBlank()) {
                                String token = s.trim();
                                String subjId = token;
                                String grade = "P";
                                int idx = token.indexOf(':');
                                if (idx >= 0) {
                                    subjId = token.substring(0, idx).trim();
                                    grade = token.substring(idx + 1).trim();
                                }
                                done.put(subjId, grade);
                            }
                }
                if (t.length >= 9) {
                    String field = t[8] == null ? "" : stripQuotes(t[8].trim());
                    if (!field.isEmpty())
                        for (String s : field.split(";"))
                            if (!s.isBlank())
                                reg.add(s.trim());
                }
                Student stu = new Student(id, prefix, first, last, dob, school, email, reg, done);
                students.put(id, stu);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private InputStream resolveStudentsInputStream(String resourcePath) {
        // 1) system property
        String sysProp = System.getProperty("students.csv.path");
        if (sysProp != null && !sysProp.isBlank()) {
            File f = new File(sysProp);
            if (f.exists() && f.isFile()) {
                try {
                    System.out.println("✔️ โหลดไฟล์จาก system property: " + f.getAbsolutePath());
                    return new FileInputStream(f);
                } catch (FileNotFoundException e) {
                    // fallthrough
                }
            }
        }

        // 2) environment variable
        String env = System.getenv("STUDENTS_CSV");
        if (env != null && !env.isBlank()) {
            File f = new File(env);
            if (f.exists() && f.isFile()) {
                try {
                    System.out.println("✔️ โหลดไฟล์จาก env STUDENTS_CSV: " + f.getAbsolutePath());
                    return new FileInputStream(f);
                } catch (FileNotFoundException e) {
                    // fallthrough
                }
            }
        }

        // 3) classpath
        InputStream in = getClass().getResourceAsStream(resourcePath);
        if (in == null) {
            // try without leading slash
            String name = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
            in = Thread.currentThread().getContextClassLoader().getResourceAsStream(name);
        }
        if (in != null) {
            System.out.println("✔️ โหลดไฟล์จาก classpath: " + resourcePath);
            return in;
        }
        System.out.println("⚠️ ไม่พบไฟล์ใน classpath: " + resourcePath + " — จะลองหาไฟล์จากระบบไฟล์ (fallback)...");

        // 4) filesystem fallbacks
        String[] fallbacks = new String[] { "src/main/resources/students.csv", "src/resources/students.csv",
                "resources/students.csv", "students.csv" };
        for (String p : fallbacks) {
            File f = new File(p);
            if (f.exists() && f.isFile()) {
                try {
                    System.out.println("✔️ โหลดไฟล์จาก: " + f.getAbsolutePath());
                    return new FileInputStream(f);
                } catch (FileNotFoundException e) {
                    // continue
                }
            }
        }

        System.out.println("❌ ไม่พบไฟล์ students.csv (classpath, env, หรือ fallback paths)");
        return null;
    }

    // ---------- Queries ----------
    public Optional<Student> findStudent(String id) {
        return Optional.ofNullable(students.get(id));
    }

    public Collection<Subject> allSubjects() {
        return subjects.values();
    }

    public Optional<Subject> findSubject(String id) {
        return Optional.ofNullable(subjects.get(id));
    }

    // For admin: list all students and assign grades
    public Collection<Student> allStudents() {
        return students.values();
    }

    public boolean assignGrade(String studentId, String subjectId, String grade) {
        Student s = students.get(studentId);
        if (s == null)
            return false;
        // Use Student.setGrade to allow clearing grade when empty and to normalize.
        s.setGrade(subjectId, grade);
        // If student had this subject in registered list, remove it (moved to
        // completed)
        s.unregister(subjectId);
        // persist changes to CSV and return success/failure
        boolean ok = writeStudentsCSV();
        // always print current students table so admin sees current in-memory state
        printStudentsTable();
        return ok;
    }

    private boolean writeStudentsCSV() {
        // write to project resources file (src/main/resources/students.csv)
        File out = new File("src/main/resources/students.csv");
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(out, false), StandardCharsets.UTF_8))) {
            bw.write("id,prefix,first,last,birthDate,school,email,completed,registered");
            bw.newLine();
            for (Student s : students.values()) {
                StringBuilder done = new StringBuilder();
                for (var e : s.getCompletedGrades().entrySet()) {
                    if (done.length() > 0)
                        done.append(";");
                    done.append(e.getKey()).append(":").append(e.getValue());
                }
                StringBuilder reg = new StringBuilder();
                for (String r : s.getRegisteredSubjectIds()) {
                    if (reg.length() > 0)
                        reg.append(";");
                    reg.append(r);
                }
                String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s",
                        s.getId(), escapeCsv(s.getPrefix()), escapeCsv(s.getFirstName()), escapeCsv(s.getLastName()),
                        s.getBirthDate().toString(), escapeCsv(s.getSchool()), escapeCsv(s.getEmail()),
                        escapeCsv(done.toString()), escapeCsv(reg.toString()));
                bw.write(line);
                bw.newLine();
            }
            bw.flush();
            System.out.println("[DATASTORE] wrote students.csv to " + out.getAbsolutePath());
            return true;
        } catch (Exception ex) {
            System.err.println("[DATASTORE] failed to write students.csv: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    private void printStudentsTable() {
        System.out.println("--- Current students table ---");
        System.out.println("id,prefix,first,last,birthDate,school,email,completed,registered");
        for (Student s : students.values()) {
            StringBuilder done = new StringBuilder();
            for (var e : s.getCompletedGrades().entrySet()) {
                if (done.length() > 0)
                    done.append(";");
                done.append(e.getKey()).append(":").append(e.getValue());
            }
            StringBuilder reg = new StringBuilder();
            for (String r : s.getRegisteredSubjectIds()) {
                if (reg.length() > 0)
                    reg.append(";");
                reg.append(r);
            }
            System.out.println(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s",
                    s.getId(), s.getPrefix(), s.getFirstName(), s.getLastName(), s.getBirthDate().toString(),
                    s.getSchool(), s.getEmail(),
                    done.toString(), reg.toString()));
        }
        System.out.println("--- end students table ---");
    }

    // Return the students table as CSV string (for UI display)
    public String studentsTableAsCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("id,prefix,first,last,birthDate,school,email,completed,registered\n");
        for (Student s : students.values()) {
            StringBuilder done = new StringBuilder();
            for (var e : s.getCompletedGrades().entrySet()) {
                if (done.length() > 0)
                    done.append(";");
                done.append(e.getKey()).append(":").append(e.getValue());
            }
            StringBuilder reg = new StringBuilder();
            for (String r : s.getRegisteredSubjectIds()) {
                if (reg.length() > 0)
                    reg.append(";");
                reg.append(r);
            }
            sb.append(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                    s.getId(), s.getPrefix(), s.getFirstName(), s.getLastName(), s.getBirthDate().toString(),
                    s.getSchool(), s.getEmail(),
                    done.toString(), reg.toString()));
        }
        return sb.toString();
    }

    private String stripQuotes(String v) {
        if (v == null)
            return "";
        String s = v.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\""))
            return s.substring(1, s.length() - 1);
        return s;
    }

    private String escapeCsv(String v) {
        if (v == null)
            return "";
        return v.replace("\"", "\"\"");
    }

    // ✅ Only subjects eligible for this student
    public java.util.List<Subject> eligibleSubjectsFor(Student stu) {
        java.util.List<Subject> list = new java.util.ArrayList<>();
        for (Subject s : subjects.values()) {
            // skip subjects the student has already completed
            if (stu.hasCompletedWithGrade(s.getId()))
                continue;
            if (stu.getRegisteredSubjectIds().contains(s.getId()))
                continue; // ยังไม่ได้ลง
            if (stu.getAge() < 15)
                continue; // อายุไม่ถึง
            String pre = s.getPrerequisiteId();
            if (pre != null && !pre.isBlank() && !stu.hasCompletedWithGrade(pre))
                continue; // ไม่มีเกรด prereq
            if (!s.hasSeat())
                continue; // เต็ม
            list.add(s);
        }
        list.sort(java.util.Comparator.comparing(Subject::getId));
        return list;
    }

    public Student setGrade(String studentId, String subjectId, String grade) {
        Student s = students.get(studentId);
        if (s == null)
            return null;
        s.setGrade(subjectId, grade); // เรียกเมธอดของ Student
        return s;
    }
}
