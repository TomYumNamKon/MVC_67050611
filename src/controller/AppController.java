package controller;

import model.*;
import view.*;
import view.dto.StudentDto;
import view.dto.SubjectDto;

import javax.swing.*;
import java.util.function.BiConsumer;

public class AppController {
    private final DataStore store;
    private model.Student currentStudent;
    private JFrame frame;

    private LoginView loginView;
    private StudentProfileView profileView;
    private RegistrationView regView;
    private SubjectDetailView detailView;

    public AppController(DataStore store) {
        this.store = store;
        frame = new JFrame("Elective Registration (MVC)");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);
    }

    // no-op BiConsumer used for initial AdminView creation to avoid unused lambda
    // warnings
    private static final BiConsumer<String, String> NOOP_BICONSUMER = AppController::noop;

    private static void noop(String a, String b) {
        try {
            if (a != null)
                a.hashCode();
            if (b != null)
                b.hashCode();
        } catch (Exception ignored) {
        }
    }

    // --------- Navigation ---------
    public void showLogin() {
        loginView = new LoginView(id -> {
            if ("admin".equalsIgnoreCase(id)) {
                String pw = JOptionPane.showInputDialog(frame, "รหัสผ่านผู้ดูแล:");
                if (pw != null && pw.equals("admin")) { // simple auth
                    showAdmin();
                    return;
                } else {
                    JOptionPane.showMessageDialog(frame, "รหัสผ่านไม่ถูกต้อง");
                    return;
                }
            }
            store.findStudent(id).ifPresentOrElse(stu -> {
                currentStudent = stu;
                showProfile();
            }, () -> JOptionPane.showMessageDialog(frame, "ไม่พบนักเรียนรหัสนี้"));
        });
        frame.setContentPane(loginView.getPanel());
        frame.setVisible(true);
    }

    private void showProfile() {
        profileView = new StudentProfileView(
                toStudentDto(currentStudent),
                this::showRegistration, // ไปหน้าลงทะเบียน
                id -> showSubjectDetail(id), // ดูรายละเอียดวิชาที่ลงไปแล้ว
                this::showLogin // ออกจากระบบ
        );
        swap(profileView.getPanel());
    }

    private void showRegistration() {
        java.util.List<Subject> options = store.eligibleSubjectsFor(currentStudent); // ✅
        java.util.List<view.dto.SubjectDto> dtoOptions = new java.util.ArrayList<>();
        for (Subject s : options)
            dtoOptions.add(toSubjectDto(s));
        regView = new RegistrationView(
                dtoOptions,
                id -> showSubjectDetail(id), // ดูรายละเอียด
                id -> tryRegister(id), // ลงทะเบียน
                this::showProfile // ปุ่มกลับ
        );
        swap(regView.getPanel());
    }

    private void showSubjectDetail(String subjectId) {
        model.Subject sub = store.findSubject(subjectId).orElse(null);
        if (sub == null) {
            JOptionPane.showMessageDialog(frame, "ไม่พบวิชา");
            return;
        }
        detailView = new SubjectDetailView(
                toSubjectDto(sub),
                () -> { // ปุ่มกลับ
                    if (regView != null && frame.getContentPane() == regView.getPanel())
                        showRegistration();
                    else
                        showProfile();
                },
                id -> tryRegister(id) // ลงจากหน้านี้ได้
        );
        swap(detailView.getPanel());
    }

    private void swap(JPanel panel) {
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }

    // Admin
    // Admin
    private void showAdmin() {
        // ดึงรายชื่อนักเรียน/วิชามาใส่หน้า Admin
        java.util.List<StudentDto> studs = new java.util.ArrayList<>();
        for (Student s : store.allStudents())
            studs.add(toStudentDto(s));
        java.util.List<SubjectDto> subs = new java.util.ArrayList<>();
        for (Subject s : store.allSubjects())
            subs.add(toSubjectDto(s));
        AdminView admin = new AdminView(
                studs,
                subs,
                NOOP_BICONSUMER,
                this::showLogin);

        // ผูก callback อัปเดตเกรด (ของจริง)
        admin.setOnAssignGrade((studentId, subjAndGrade) -> {
            String[] parts = subjAndGrade.split(":", 2);
            if (parts.length < 2)
                return; // กัน input พัง
            String subj = parts[0].trim();
            String grade = parts[1].trim();

            System.out.println("[CONTROLLER] assigning grade -> student=" + studentId
                    + " subject=" + subj + " grade=" + grade);

            // ✅ อัปเดตที่ Model จริง ๆ ผ่าน DataStore
            boolean ok = store.assignGrade(studentId, subj, grade);
            System.out.println("[CONTROLLER] assignGrade returned: " + ok);

            if (ok) {
                JOptionPane.showMessageDialog(frame,
                        "บันทึกเกรดเรียบร้อย: " + studentId + " -> " + subj + " = " + grade);
            } else {
                JOptionPane.showMessageDialog(frame, "ไม่สามารถบันทึกได้");
            }

            // refresh รายชื่อนักเรียนในหน้า Admin (convert to DTOs)
            java.util.List<StudentDto> freshList = new java.util.ArrayList<>();
            for (Student s : store.allStudents())
                freshList.add(toStudentDto(s));
            admin.refreshStudents(freshList);

            // อัปเดตข้อมูลนักเรียนที่เลือกแสดงอยู่ (ถ้ามี)
            store.findStudent(studentId).ifPresent(s -> admin.updateStudentInfo(toStudentDto(s)));

            // ให้ Swing รีเฟรชหน้าจอแน่ ๆ
            SwingUtilities.invokeLater(() -> {
                admin.getPanel().revalidate();
                admin.getPanel().repaint();
            });

            // ถ้านักเรียนที่ล็อกอินอยู่คือคนเดียวกัน → รีเฟรชหน้าโปรไฟล์/หน้าลงทะเบียน
            if (currentStudent != null && currentStudent.getId().equals(studentId)) {
                store.findStudent(studentId).ifPresent(fresh -> {
                    currentStudent = fresh;
                    if (profileView != null) {
                        profileView.updateStudent(toStudentDto(fresh));
                        profileView.getPanel().revalidate();
                        profileView.getPanel().repaint();
                    }
                    if (regView != null) {
                        java.util.List<Subject> opt = store.eligibleSubjectsFor(currentStudent);
                        java.util.List<view.dto.SubjectDto> dto = new java.util.ArrayList<>();
                        for (Subject s : opt)
                            dto.add(toSubjectDto(s));
                        regView.refreshSubjects(dto);
                        regView.getPanel().revalidate();
                        regView.getPanel().repaint();
                    }
                });
            }
        });

        // เวลาเลือกนักเรียนในตาราง/ลิสต์ ให้โชว์รายละเอียด
        admin.setOnSelectStudent(id -> store.findStudent(id).ifPresent(s -> admin.updateStudentInfo(toStudentDto(s))));

        // แสดงหน้า Admin
        swap(admin.getPanel());
    }

    // --------- Actions ---------
    private void tryRegister(String subjectId) {
        model.Subject sub = store.findSubject(subjectId).orElse(null);
        if (sub == null) {
            JOptionPane.showMessageDialog(frame, "ไม่พบวิชา");
            return;
        }

        // กติกาเดียวกับ eligible (ป้องกันเข้าทางลัด)
        if (currentStudent.getAge() < 15) {
            JOptionPane.showMessageDialog(frame, "อายุต่ำกว่า 15 ปี");
            return;
        }
        String pre = sub.getPrerequisiteId();
        if (pre != null && !pre.isBlank() && !currentStudent.hasCompletedWithGrade(pre)) {
            JOptionPane.showMessageDialog(frame, "ยังไม่ผ่านวิชาบังคับก่อน: " + pre);
            return;
        }
        if (currentStudent.getRegisteredSubjectIds().contains(sub.getId())) {
            JOptionPane.showMessageDialog(frame, "ลงวิชานี้แล้ว");
            return;
        }
        if (!sub.hasSeat()) {
            JOptionPane.showMessageDialog(frame, "วิชานี้เต็มแล้ว");
            return;
        }

        currentStudent.register(sub.getId());
        sub.incrementEnrolled();
        JOptionPane.showMessageDialog(frame, "ลงทะเบียนสำเร็จ: " + sub.getId());
        System.out.println("[INFO] Student " + currentStudent.getId() + " registered subjects => "
                + currentStudent.getRegisteredSubjectIds());
        // refresh registration view if visible
        if (regView != null) {
            java.util.List<Subject> opt = store.eligibleSubjectsFor(currentStudent);
            java.util.List<view.dto.SubjectDto> dto = new java.util.ArrayList<>();
            for (Subject s : opt)
                dto.add(toSubjectDto(s));
            regView.refreshSubjects(dto);
            regView.getPanel().revalidate();
            regView.getPanel().repaint();
        }
        // refresh profile view
        if (profileView != null) {
            profileView.updateStudent(toStudentDto(currentStudent));
            profileView.getPanel().revalidate();
            profileView.getPanel().repaint();
        }
        showProfile(); // กลับหน้าโปรไฟล์
    }

    // --- DTO helpers ---
    private StudentDto toStudentDto(Student s) {
        if (s == null)
            return null;
        return new StudentDto(s.getId(), s.getPrefix(), s.getFirstName(), s.getLastName(), s.getAge(), s.getSchool(),
                s.getEmail(), s.getRegisteredSubjectIds(), s.getCompletedGrades());
    }

    private SubjectDto toSubjectDto(Subject s) {
        if (s == null)
            return null;
        return new SubjectDto(s.getId(), s.getName(), s.getCredit(), s.getTeacher(), s.getPrerequisiteId(),
                s.getMaxSeats(), s.getEnrolled());
    }
}
