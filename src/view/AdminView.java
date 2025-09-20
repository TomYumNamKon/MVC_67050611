package view;

import view.dto.StudentDto;
import view.dto.SubjectDto;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class AdminView {
    private final JPanel panel;
    private final JTextArea info;
    private Consumer<String> onSelectStudent;
    private BiConsumer<String, String> onAssignGrade;
    private final JList<String> list;
    private DefaultListModel<String> listModel;
    private JComboBox<String> subjectBox;

    public AdminView(List<StudentDto> students, List<SubjectDto> subjects,
            BiConsumer<String, String> onAssignGrade,
            Runnable onBack) {
        panel = new JPanel(new BorderLayout());
        TopBar bar = new TopBar("Admin - จัดการเกรด", new JButton("กลับ"));
        panel.add(bar, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();
        for (StudentDto s : students)
            model.addElement(s.id + " - " + s.getFullName());
        listModel = new DefaultListModel<>();
        for (StudentDto s : students)
            listModel.addElement(s.id + " - " + s.getFullName());
        list = new JList<>(listModel);
        panel.add(new JScrollPane(list), BorderLayout.WEST);

        JPanel center = new JPanel(new GridLayout(0, 1));
        info = new JTextArea(10, 30);
        info.setEditable(false);
        center.add(new JScrollPane(info));

        JPanel assign = new JPanel();
        subjectBox = new JComboBox<>();
        // initially populate with all subjects (optional)
        for (SubjectDto sub : subjects)
            subjectBox.addItem(sub.id);
        JTextField gradeField = new JTextField(3);
        JButton btnAssign = new JButton("บันทึกเกรด");
        assign.add(new JLabel("รหัสวิชา:"));
        assign.add(subjectBox);
        assign.add(new JLabel("เกรด:"));
        assign.add(gradeField);
        assign.add(btnAssign);
        center.add(assign);

        panel.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnBack = new JButton("กลับ");
        bottom.add(btnBack);
        panel.add(bottom, BorderLayout.SOUTH);

        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String sel = list.getSelectedValue();
                if (sel != null) {
                    String id = sel.split(" - ")[0].trim();
                    if (onSelectStudent != null)
                        onSelectStudent.accept(id);
                }
            }
        });

        btnAssign.addActionListener(e -> {
    String sel = list.getSelectedValue();
    if (sel == null) {
        JOptionPane.showMessageDialog(panel, "กรุณาเลือกนักเรียน");
        return;
    }
    String sid = sel.split(" - ")[0].trim();
    String subj = (String) subjectBox.getSelectedItem();
    String grade = gradeField.getText().trim();
    if (subj == null || subj.isEmpty() || grade.isEmpty()) {
        JOptionPane.showMessageDialog(panel, "กรอกทั้งรหัสวิชาและเกรด");
        return;
    }

    // ✅ เรียก assign grade ที่ Controller
    if (onAssignGrade != null) {
        onAssignGrade.accept(sid, subj + ":" + grade);
    }

    // ✅ รีเฟรชแสดงผลนักเรียนทันที
    if (onSelectStudent != null) {
        onSelectStudent.accept(sid);    // บังคับให้โหลดข้อมูลใหม่จาก Store มาอัปเดต info/subjectBox
    }

    // reset UI
    if (subjectBox.getItemCount() > 0)
        subjectBox.setSelectedIndex(0);
    gradeField.setText("");
    });

        btnBack.addActionListener(e -> onBack.run());
    }

    public JPanel getPanel() {
        return panel;
    }

    public void setOnSelectStudent(Consumer<String> cb) {
        this.onSelectStudent = cb;
    }

    public void setOnAssignGrade(BiConsumer<String, String> cb) {
        this.onAssignGrade = cb;
    }

    public void updateStudentInfo(StudentDto s) {
        if (s == null) {
            info.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(s.id).append("\n");
        sb.append("Name: ").append(s.getFullName()).append("\n");
        sb.append("Age: ").append(s.age).append("\n");
        sb.append("School: ").append(s.registeredSubjectIds.isEmpty() ? "(ยังไม่ได้ลงทะเบียน)" : "").append("\n");
        sb.append("Registered: \n");
        if (s.registeredSubjectIds.isEmpty())
            sb.append("  (ยังไม่มี)\n");
        else
            for (String id : s.registeredSubjectIds)
                sb.append("  - ").append(id).append("\n");
        sb.append("Completed Grades: \n");
        if (s.completedGrades.isEmpty())
            sb.append("  (ยังไม่มี)\n");
        else
            for (java.util.Map.Entry<String, String> e : s.completedGrades.entrySet())
                sb.append("  - ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        info.setText(sb.toString());
        // update subject dropdown to show student's registered and completed subjects
        subjectBox.removeAllItems();
        // registered subjects first
        for (String id : s.registeredSubjectIds)
            subjectBox.addItem(id);
        // then completed subjects that might not be in registered set
        for (String id : s.completedGrades.keySet())
            if (!s.registeredSubjectIds.contains(id))
                subjectBox.addItem(id);
    }

    public void refreshStudents(java.util.List<StudentDto> students) {
        String sel = list.getSelectedValue();
        String selId = null;
        if (sel != null)
            selId = sel.split(" - ")[0].trim();
        listModel.clear();
        for (StudentDto s : students)
            listModel.addElement(s.id + " - " + s.getFullName());
        // restore selection
        if (selId != null) {
            for (int i = 0; i < listModel.size(); i++) {
                if (listModel.get(i).startsWith(selId)) {
                    list.setSelectedIndex(i);
                    break;
                }
            }
        }
        
    }
}
