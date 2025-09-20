package view;

import javax.swing.*;
import java.awt.*;

public class TopBar extends JPanel {
    public TopBar(String title, JButton... trailingButtons){
        super(new BorderLayout());
        JLabel lbl = new JLabel("  " + title);
        add(lbl, BorderLayout.WEST);
        JPanel right = new JPanel();
        if (trailingButtons != null){
            for (JButton b : trailingButtons) right.add(b);
        }
        add(right, BorderLayout.EAST);
        setBorder(BorderFactory.createMatteBorder(0,0,1,0,java.awt.Color.LIGHT_GRAY));
    }
}
