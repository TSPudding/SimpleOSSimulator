package os.simulation.gui;

import os.simulation.memory.PageFrame;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MemoryPanel extends JPanel {

    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);
    private final JLabel hitRateLabel = new JLabel("命中率: 0%");
    private final JLabel statLabel = new JLabel("访问: 0, 命中: 0");

    public MemoryPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("内存页框"));
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(hitRateLabel, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(150, 200));
    }

    public void updateMemory(List<PageFrame> frames, double hitRate) {
        model.clear();
        for (PageFrame frame : frames) {
            String text = frame.isFree()
                    ? "空"
                    : "P" + frame.getOwner().getPid() + " 页" + frame.getPageNumber();
            model.addElement(text);
        }
        hitRateLabel.setText(String.format("命中率: %.1f%%", hitRate * 100));
    }
}
