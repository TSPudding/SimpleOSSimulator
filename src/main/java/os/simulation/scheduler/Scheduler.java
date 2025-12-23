package os.simulation.scheduler;

import os.simulation.memory.MemoryManager;
import os.simulation.memory.PageFault;
import os.simulation.process.Instruction;
import os.simulation.process.PCB;
import os.simulation.process.ProcessState;

import java.util.LinkedList;
import java.util.Queue;

public class Scheduler {

    // 三个就绪队列
    private final Queue<PCB> q0 = new LinkedList<>();
    private final Queue<PCB> q1 = new LinkedList<>();
    private final Queue<PCB> q2 = new LinkedList<>();
    private final Queue<PageFault> blockedFaults = new LinkedList<>();


    // 当前运行的进程
    private PCB runningProcess = null;

    // 时间片
    private static final int Q0_TIME_SLICE = 1;
    private static final int Q1_TIME_SLICE = 2;
    private static final int Q2_TIME_SLICE = 4;

    private final MemoryManager memoryManager;

    public Scheduler(MemoryManager memoryManager) {
        this.memoryManager = memoryManager;
    }


    /**
     * 新进程进入系统（默认 Q0）
     */
    public void addProcess(PCB pcb) {
        pcb.setState(ProcessState.READY);
        pcb.setQueueLevel(0); // 默认 Q0
        q0.offer(pcb);
        System.out.println("进程 P" + pcb.getPid() + " 进入 Q0");
    }

    /**
     * 调度一次 CPU
     */
    public void schedule() {
        if (runningProcess == null) {
            runningProcess = selectNextProcess();
            if (runningProcess == null) {
                System.out.println("CPU 空闲");
                return;
            }
            runningProcess.setState(ProcessState.RUNNING);
        }

        executeProcess(runningProcess);
    }

    /**
     * 选择下一个运行进程
     */
    private PCB selectNextProcess() {
        if (!q0.isEmpty()) return q0.poll();
        if (!q1.isEmpty()) return q1.poll();
        if (!q2.isEmpty()) return q2.poll();
        return null;
    }

    /**
     * 执行进程一个时间片
     */
    private void executeProcess(PCB pcb) {
        int timeSlice = getTimeSlice(pcb);
        System.out.println("运行进程 P" + pcb.getPid() + "，时间片=" + timeSlice);

        for (int i = 0; i < timeSlice; i++) {
            if (!pcb.hasMoreInstructions()) {
                pcb.setState(ProcessState.FINISHED);
                System.out.println("进程 P" + pcb.getPid() + " 执行完毕");
                runningProcess = null;
                return;
            }

            Instruction instr = pcb.nextInstruction();
            System.out.println("P" + pcb.getPid() + " 执行指令: " + instr);

// ===== 1. 访存指令（READ / WRITE）=====
            if (instr.getType() == Instruction.Type.READ ||
                    instr.getType() == Instruction.Type.WRITE) {

                PageFault fault =
                        memoryManager.accessPage(pcb, instr.getPageNumber());

                if (fault != null) {
                    pcb.setState(ProcessState.BLOCKED);
                    blockedFaults.offer(fault);

                    System.out.println(
                            "P" + pcb.getPid() +
                                    " 缺页（页 " + instr.getPageNumber() + "），进入阻塞"
                    );

                    runningProcess = null;
                    return;
                } else {
                    // 命中情况
                    System.out.println(
                            "P" + pcb.getPid() +
                                    " 访问页 " + instr.getPageNumber() + " 命中"
                    );
                }
            }

// ===== 2. IO 指令 =====
            if (instr.getType() == Instruction.Type.IO) {
                pcb.setState(ProcessState.BLOCKED);
                System.out.println("P" + pcb.getPid() + " IO 阻塞");
                runningProcess = null;
                return;
            }

// ===== 3. CALC 什么都不做 =====

        }

        // 时间片用完未完成
        downgradeAndRequeue(pcb);
        runningProcess = null;
    }

    /**
     * 获取时间片
     */
    private int getTimeSlice(PCB pcb) {
        if (pcb.getQueueLevel() == 0) {
            return Q0_TIME_SLICE;
        } else if (pcb.getQueueLevel() == 1) {
            return Q1_TIME_SLICE;
        } else {
            return Q2_TIME_SLICE;
        }
    }

    /**
     * 降级并重新入队
     */
    private void downgradeAndRequeue(PCB pcb) {
        pcb.setState(ProcessState.READY);

        int level = pcb.getQueueLevel();
        if (level == 0) {
            pcb.setQueueLevel(1);
            q1.offer(pcb);
            System.out.println("P" + pcb.getPid() + " 从 Q0 降级到 Q1");
        } else if (level == 1) {
            pcb.setQueueLevel(2);
            q2.offer(pcb);
            System.out.println("P" + pcb.getPid() + " 从 Q1 降级到 Q2");
        } else {
            q2.offer(pcb);
            System.out.println("P" + pcb.getPid() + " 留在 Q2");
        }
    }

    private void handlePageFaults() {
        int size = blockedFaults.size();

        for (int i = 0; i < size; i++) {
            PageFault fault = blockedFaults.poll();
            fault.tick();

            if (fault.isFinished()) {
                memoryManager.handlePageFault(fault);

                PCB pcb = fault.getPcb();
                pcb.setState(ProcessState.READY);
                addProcess(pcb);

                System.out.println("P" + pcb.getPid() + " 调页完成，重新进入就绪队列");
            } else {
                blockedFaults.offer(fault);
            }
        }
    }

    public void tick() {
        handlePageFaults();
        schedule();
    }

}
