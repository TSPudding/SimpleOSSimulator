package os.simulation.core;

import os.simulation.memory.PageReplaceStrategy;
import os.simulation.process.Instruction;
import os.simulation.process.PCB;
import os.simulation.scheduler.MFQScheduler;

public class Main {

    public static void main(String[] args) {

        MFQScheduler scheduler = new MFQScheduler();

        // 创建进程 P1
        PCB p1 = new PCB(1, 5);
        p1.addInstruction(new Instruction(Instruction.Type.READ, 0));
        p1.addInstruction(new Instruction(Instruction.Type.READ, 1));
        p1.addInstruction(new Instruction(Instruction.Type.READ, 0)); // 这次应该命中
        p1.addInstruction(new Instruction(Instruction.Type.WRITE, 1)); // 这次应该命中
        p1.addInstruction(new Instruction(Instruction.Type.READ, 2));
        p1.addInstruction(new Instruction(Instruction.Type.READ, 0)); // 这次应该命中

        // 创建进程 P2
        PCB p2 = new PCB(2, 3);
        p2.addInstruction(new Instruction(Instruction.Type.READ, 0));
        p2.addInstruction(new Instruction(Instruction.Type.READ, 1));
        p2.addInstruction(new Instruction(Instruction.Type.READ, 0)); // 这次应该命中

        // 加入调度器
        scheduler.addProcess(p1);
        scheduler.addProcess(p2);

        // 模拟系统运行直到 CPU 空闲
        for (int i = 0; i < 20; i++) { // 简单循环，实际可改成 while 循环直到所有进程 FINISHED
            scheduler.schedule();
            System.out.println("总访问次数: " + scheduler.getMemoryManager().getTotalAccess() + 
                             ", 命中次数: " + scheduler.getMemoryManager().getHitCount() +
                             ", 命中率: " + String.format("%.2f%%", scheduler.getMemoryManager().getHitRate() * 100));
            System.out.println("------------");
        }
    }
}