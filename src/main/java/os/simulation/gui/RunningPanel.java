package os.simulation.gui;

import javax.swing.*;
import java.awt.*;

public class RunningPanel extends JPanel {

    private final JLabel label = new JLabel("CPU: 空闲");

    public RunningPanel() {
        setBorder(BorderFactory.createTitledBorder("CPU"));
        setLayout(new BorderLayout());
        label.setHorizontalAlignment(SwingConstants.CENTER);
        add(label, BorderLayout.CENTER);
        setPreferredSize(new Dimension(150, 80));
    }

    public void updateRunning(Integer pid) {
        if (pid == null) {
            label.setText("CPU: 空闲");
        } else {
            label.setText("CPU: P" + pid);
        }
    }
}
