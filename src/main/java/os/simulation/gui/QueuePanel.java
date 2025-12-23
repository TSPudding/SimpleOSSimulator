package os.simulation.gui;

import os.simulation.process.PCB;

import javax.swing.*;
import java.awt.*;
import java.util.Queue;

public class QueuePanel extends JPanel {

    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);

    public QueuePanel(String title) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder(title));
        add(new JScrollPane(list), BorderLayout.CENTER);
        setPreferredSize(new Dimension(150, 200));
    }

    public void updateQueue(Queue<PCB> queue) {
        model.clear();
        for (PCB pcb : queue) {
            model.addElement("P" + pcb.getPid());
        }
    }

}
