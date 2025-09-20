package view;

import view.dto.SubjectDto;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class SubjectDetailView {
    private final JPanel panel;

    public SubjectDetailView(SubjectDto s, Runnable onBack, Consumer<String> onRegister) {
        panel = new JPanel(new BorderLayout());

        JButton backTop = new JButton("กลับ");
        JButton regTop = new JButton("ลงทะเบียนวิชานี้");
        TopBar bar = new TopBar("รายละเอียดวิชา", backTop, regTop);
        panel.add(bar, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(0, 1));
        center.add(new JLabel("รหัส: " + s.id));
        center.add(new JLabel("ชื่อวิชา: " + s.name));
        center.add(new JLabel("อาจารย์: " + s.teacher));
        center.add(new JLabel("หน่วยกิต: " + s.credit));
        center.add(new JLabel("วิชาบังคับก่อน: " + (s.prerequisiteId == null ? "-" : s.prerequisiteId)));
        center.add(new JLabel("จำนวนสูงสุด: " + (s.maxSeats < 0 ? "ไม่จำกัด" : s.maxSeats)));
        center.add(new JLabel("ลงทะเบียนแล้ว: " + s.enrolled));
        panel.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton back = new JButton("กลับ");
        JButton reg = new JButton("ลงทะเบียนวิชานี้");
        bottom.add(back);
        bottom.add(reg);
        panel.add(bottom, BorderLayout.SOUTH);

        backTop.addActionListener(e -> onBack.run());
        back.addActionListener(e -> onBack.run());
        regTop.addActionListener(e -> onRegister.accept(s.id));
        reg.addActionListener(e -> onRegister.accept(s.id));
    }

    public JPanel getPanel() {
        return panel;
    }
}
