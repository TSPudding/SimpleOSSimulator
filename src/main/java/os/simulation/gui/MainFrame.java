package os.simulation.gui;

import os.simulation.scheduler.MFQScheduler;
import os.simulation.scheduler.SchedulerEvent;

import javax.swing.*;
import java.awt.*;
import java.util.Queue;

public class MainFrame extends JFrame {

    private final MFQScheduler scheduler;
    private final JTextArea logArea;
    private final MemoryPanel memoryPanel = new MemoryPanel();
    private final RunningPanel runningPanel = new RunningPanel();

    private final QueuePanel q0Panel = new QueuePanel("Q0");
    private final QueuePanel q1Panel = new QueuePanel("Q1");
    private final QueuePanel q2Panel = new QueuePanel("Q2");
    private final QueuePanel blockedPanel = new QueuePanel("BLOCKED");

    public MainFrame(MFQScheduler scheduler) {
        this.scheduler = scheduler;

        setTitle("多级反馈队列调度模拟");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== 日志区 =====
        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(logArea);

        // ===== 控制区 =====
        JButton stepButton = new JButton("调度一步");
        stepButton.addActionListener(e -> stepOnce());

        JPanel controlPanel = new JPanel();
        controlPanel.add(stepButton);

        // ===== 中心显示区 =====
        JPanel centerPanel = new JPanel(new GridLayout(1, 5));
        centerPanel.add(runningPanel);
        centerPanel.add(q0Panel);
        centerPanel.add(q1Panel);
        centerPanel.add(q2Panel);
        centerPanel.add(blockedPanel);
        centerPanel.add(memoryPanel);

        add(controlPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(logScroll, BorderLayout.SOUTH);
    }

    private void stepOnce() {
        scheduler.schedule();

        // 更新队列显示
        q0Panel.updateQueue(scheduler.getQ0Snapshot());
        q1Panel.updateQueue(scheduler.getQ1Snapshot());
        q2Panel.updateQueue(scheduler.getQ2Snapshot());
        blockedPanel.updateQueue(scheduler.getBlockedSnapshot());
        memoryPanel.updateMemory(
                scheduler.getMemoryManager().getFramesSnapshot(),
                scheduler.getMemoryManager().getHitRate()
        );

        if (scheduler.getRunningProcess() != null) {
            runningPanel.updateRunning(
                    scheduler.getRunningProcess().getPid()
            );
        } else {
            runningPanel.updateRunning(null);
        }


        // 输出事件日志
        Queue<SchedulerEvent> events = scheduler.getEventSnapshot();
        scheduler.clearEvents();
        for (SchedulerEvent e : events) {
            logArea.append(e.getMessage() + "\n");
        }
    }
}