package os.simulation.core;

import os.simulation.gui.MainFrame;
import os.simulation.process.Instruction;
import os.simulation.process.PCB;
import os.simulation.scheduler.MFQScheduler;

import javax.swing.*;

public class GuiMain {

    public static void main(String[] args) {

        MFQScheduler scheduler = new MFQScheduler();

        // ===== 测试进程 P1 =====
        PCB p1 = new PCB(1, 5);
        p1.addInstruction(new Instruction(Instruction.Type.READ, 0));
        p1.addInstruction(new Instruction(Instruction.Type.READ, 1));
        p1.addInstruction(new Instruction(Instruction.Type.READ, 0)); // 应该命中
        p1.addInstruction(new Instruction(Instruction.Type.WRITE, 1)); // 应该命中
        p1.addInstruction(new Instruction(Instruction.Type.READ, 2));
        p1.addInstruction(new Instruction(Instruction.Type.READ, 0)); // 应该命中

        // ===== 测试进程 P2 =====
        PCB p2 = new PCB(2, 3);
        p2.addInstruction(new Instruction(Instruction.Type.READ, 0));
        p2.addInstruction(new Instruction(Instruction.Type.CALC));
        p2.addInstruction(new Instruction(Instruction.Type.READ, 1));  
        p2.addInstruction(new Instruction(Instruction.Type.WRITE, 2));
        p2.addInstruction(new Instruction(Instruction.Type.READ, 0));  // 应该命中

        scheduler.addProcess(p1);
        scheduler.addProcess(p2);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(scheduler);
            frame.setVisible(true);
        });
    }
}