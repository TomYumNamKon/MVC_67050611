package view;

import view.dto.StudentDto;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class StudentProfileView {
    private final JPanel panel;
    private JLabel lblId;
    private JLabel lblName;
    private JLabel lblAge;
    private DefaultListModel<String> regModel;
    private JList<String> regList;

    public StudentProfileView(StudentDto stu,
            Runnable onGoRegister,
            Consumer<String> onShowDetailOfRegistered,
            Runnable onLogout) {
        panel = new JPanel(new BorderLayout());

        JButton btnReg = new JButton("ลงทะเบียนวิชาใหม่");
        JButton btnLogout = new JButton("ออกจากระบบ");
        TopBar bar = new TopBar("โปรไฟล์นักเรียน", btnLogout, btnReg);
        panel.add(bar, BorderLayout.NORTH);

        btnReg.addActionListener(e -> onGoRegister.run());
        btnLogout.addActionListener(e -> onLogout.run());

        JPanel top = new JPanel(new GridLayout(0, 1));
        lblId = new JLabel("รหัส: " + stu.id);
        lblName = new JLabel("ชื่อ: " + stu.getFullName());
        lblAge = new JLabel("อายุ: " + stu.age);
        top.add(lblId);
        top.add(lblName);
        top.add(lblAge);
        panel.add(top, BorderLayout.WEST);

        regModel = new DefaultListModel<>();
        if (stu.registeredSubjectIds.isEmpty())
            regModel.addElement("(ยังไม่มีรายวิชาที่ลงทะเบียน)");
        else
            for (String id : stu.registeredSubjectIds)
                regModel.addElement(id);
        regList = new JList<>(regModel);
        panel.add(new JScrollPane(regList), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnDetail = new JButton("ดูรายละเอียดวิชาที่เลือก");
        JButton btnBack = new JButton("กลับ");
        bottom.add(btnDetail);
        bottom.add(btnBack);
        panel.add(bottom, BorderLayout.SOUTH);

        btnDetail.addActionListener(e -> {
            String sel = regList.getSelectedValue();
            if (sel != null && !sel.startsWith("("))
                onShowDetailOfRegistered.accept(sel);
            else
                JOptionPane.showMessageDialog(panel, "กรุณาเลือกวิชา");
        });
        btnBack.addActionListener(e -> onLogout.run());
    }

    public JPanel getPanel() {
        return panel;
    }

    public void updateStudent(StudentDto stu) {
        if (stu == null)
            return;
        lblId.setText("รหัส: " + stu.id);
        lblName.setText("ชื่อ: " + stu.getFullName());
        lblAge.setText("อายุ: " + stu.age);
        regModel.clear();
        if (stu.registeredSubjectIds.isEmpty())
            regModel.addElement("(ยังไม่มีรายวิชาที่ลงทะเบียน)");
        else
            for (String id : stu.registeredSubjectIds)
                regModel.addElement(id);
    }
}
