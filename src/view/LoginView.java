package view;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class LoginView {
    private final JPanel panel;

    public LoginView(Consumer<String> onLogin){
        panel = new JPanel(new BorderLayout());

        JButton dummy = new JButton("ช่วยเหลือ");
        TopBar bar = new TopBar("เข้าสู่ระบบ", dummy);
        panel.add(bar, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        var c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.gridx = 0; c.gridy = 0;
        center.add(new JLabel("ใส่รหัสนักเรียน 8 หลัก (ขึ้นต้น 69):"), c);
        c.gridy++;
        JTextField idField = new JTextField(20);
        center.add(idField, c);
        c.gridy++;
        JButton btn = new JButton("เข้าสู่ระบบ");
        center.add(btn, c);

        btn.addActionListener(e -> onLogin.accept(idField.getText().trim()));
        panel.add(center, BorderLayout.CENTER);
    }

    public JPanel getPanel(){ return panel; }
}
