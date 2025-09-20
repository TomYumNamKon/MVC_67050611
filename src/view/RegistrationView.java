package view;

import view.dto.SubjectDto;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class RegistrationView {
    private final JPanel panel;
    private JTable table;
    private java.util.List<SubjectDto> currentSubjects;

    public RegistrationView(List<SubjectDto> subjects,
            Consumer<String> onShowDetail,
            Consumer<String> onRegister,
            Runnable onBack) {
        panel = new JPanel(new BorderLayout());

        JButton btnBackTop = new JButton("กลับ");
        TopBar bar = new TopBar("รายวิชาที่ลงได้", btnBackTop);
        panel.add(bar, BorderLayout.NORTH);

        this.currentSubjects = subjects;
        String[] cols = { "รหัส", "ชื่อวิชา", "ครู", "หน่วยกิต", "สูงสุด", "ปัจจุบัน", "prereq" };
        String[][] rows = subjects.stream().map(s -> new String[] {
                s.id, s.name, s.teacher,
                String.valueOf(s.credit),
                s.maxSeats < 0 ? "ไม่จำกัด" : String.valueOf(s.maxSeats),
                String.valueOf(s.enrolled),
                s.prerequisiteId == null ? "-" : s.prerequisiteId
        }).toArray(String[][]::new);

        table = new JTable(rows, cols);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnDetail = new JButton("ดูรายละเอียด");
        JButton btnReg = new JButton("ลงทะเบียน");
        JButton btnBackBottom = new JButton("กลับ");
        bottom.add(btnDetail);
        bottom.add(btnReg);
        bottom.add(btnBackBottom);
        panel.add(bottom, BorderLayout.SOUTH);

        btnDetail.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0)
                onShowDetail.accept((String) table.getValueAt(r, 0));
            else
                JOptionPane.showMessageDialog(panel, "กรุณาเลือกวิชา");
        });
        btnReg.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0)
                onRegister.accept((String) table.getValueAt(r, 0));
            else
                JOptionPane.showMessageDialog(panel, "กรุณาเลือกวิชา");
        });

        btnBackTop.addActionListener(e -> onBack.run());
        btnBackBottom.addActionListener(e -> onBack.run());
    }

    public JPanel getPanel() {
        return panel;
    }

    public void refreshSubjects(java.util.List<SubjectDto> subjects) {
        this.currentSubjects = subjects;
        String[] cols = { "รหัส", "ชื่อวิชา", "ครู", "หน่วยกิต", "สูงสุด", "ปัจจุบัน", "prereq" };
        String[][] rows = subjects.stream().map(s -> new String[] {
                s.id, s.name, s.teacher,
                String.valueOf(s.credit),
                s.maxSeats < 0 ? "ไม่จำกัด" : String.valueOf(s.maxSeats),
                String.valueOf(s.enrolled),
                s.prerequisiteId == null ? "-" : s.prerequisiteId
        }).toArray(String[][]::new);
        table.setModel(new javax.swing.table.DefaultTableModel(rows, cols));
        table.revalidate();
        table.repaint();
    }
}
