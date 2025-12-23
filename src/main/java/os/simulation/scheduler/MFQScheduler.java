package os.simulation.scheduler;

import os.simulation.memory.MemoryManager;
import os.simulation.memory.PageFault;
import os.simulation.memory.PageReplaceStrategy;
import os.simulation.process.Instruction;
import os.simulation.process.PCB;
import os.simulation.process.ProcessState;

import java.util.LinkedList;
import java.util.Queue;

public class MFQScheduler {
    private final MemoryManager memoryManager =
            new MemoryManager(3, PageReplaceStrategy.LRU);
//    private final MemoryManager memoryManager =
//            new MemoryManager(3, PageReplaceStrategy.FIFO);

    private final Queue<PCB> q0 = new LinkedList<>();
    private final Queue<PCB> q1 = new LinkedList<>();
    private final Queue<PCB> q2 = new LinkedList<>();
    private final Queue<PCB> blockedQueue = new LinkedList<>();

    private final Queue<SchedulerEvent> eventQueue = new LinkedList<>();

    private PCB runningProcess = null;

    // 时间片定义
    private static final int Q0_TIME_SLICE = 1;
    private static final int Q1_TIME_SLICE = 2;
    private static final int Q2_TIME_SLICE = 4;

    /**
     * 新建进程加入调度系统
     */
    public void addProcess(PCB pcb) {
        pcb.setState(ProcessState.READY);
        pcb.setQueueLevel(0);
        q0.offer(pcb);
        logEvent(
                SchedulerEventType.PROCESS_ARRIVE,
                "进程 P" + pcb.getPid() + " 进入 Q0"
        );
    }


    /**
     * 阻塞队列处理
     */
    private void checkBlockedQueue() {
        if (!blockedQueue.isEmpty()) {
            PCB pcb = blockedQueue.poll();
            pcb.setState(ProcessState.READY);
            pcb.setQueueLevel(0);
            q0.offer(pcb);

            logEvent(
                    SchedulerEventType.PROCESS_WAKEUP,
                    "P" + pcb.getPid() + " IO 完成，返回 Q0"
            );
        }
    }

    /**
     * 调度一次 CPU
     */
    public void schedule() {
        checkBlockedQueue();

        if (runningProcess == null) {
            runningProcess = selectNextProcess();
            if (runningProcess == null) {
                logEvent(
                        SchedulerEventType.CPU_IDLE,
                        "CPU 空闲"
                );
                return;
            }
            runningProcess.setState(ProcessState.RUNNING);

            logEvent(
                    SchedulerEventType.PROCESS_RUN,
                    "运行进程 P" + runningProcess.getPid()
            );
        }

        executeProcess(runningProcess);
    }

    /**
     * 选择下一个进程
     */
    private PCB selectNextProcess() {
        if (!q0.isEmpty()) return q0.poll();
        if (!q1.isEmpty()) return q1.poll();
        if (!q2.isEmpty()) return q2.poll();
        return null;
    }

    /**
     * 执行进程（模拟时间片）
     */
    private void executeProcess(PCB pcb) {
        int timeSlice = getTimeSlice(pcb);

        for (int i = 0; i < timeSlice; i++) {

            if (!pcb.hasMoreInstructions()) {
                pcb.setState(ProcessState.FINISHED);
                logEvent(
                        SchedulerEventType.PROCESS_FINISH,
                        "进程 P" + pcb.getPid() + " 执行完毕"
                );
                runningProcess = null;
                return;
            }

            Instruction instr = pcb.nextInstruction();

            logEvent(
                    SchedulerEventType.PROCESS_EXECUTE,
                    "P" + pcb.getPid() + " 执行指令: " + instr
            );

            switch (instr.getType()) {
                case CALC:
                    break;

                case IO: {
                    pcb.setState(ProcessState.BLOCKED);
                    blockedQueue.offer(pcb);
                    logEvent(
                            SchedulerEventType.PROCESS_BLOCK,
                            "P" + pcb.getPid() + " 进入阻塞队列"
                    );
                    runningProcess = null;
                    return;
                }

                case READ: 
                case WRITE: {

                    PageFault fault = memoryManager.accessPage(pcb, instr.getPageNumber());
                    if (fault != null) {
                        // 处理缺页中断
                        memoryManager.handlePageFault(fault);
                        // 将页面添加到进程的页表中
                        pcb.addPage(instr.getPageNumber());
                    } else {
                        // 页面命中，也确保页面在页表中
                        pcb.addPage(instr.getPageNumber());
                    }
                }
            }
        }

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
            logEvent(
                    SchedulerEventType.PROCESS_DOWNGRADE,
                    "P" + pcb.getPid() + " 从 Q0 降级到 Q1"
            );
        } else if (level == 1) {
            pcb.setQueueLevel(2);
            q2.offer(pcb);
            logEvent(
                    SchedulerEventType.PROCESS_DOWNGRADE,
                    "P" + pcb.getPid() + " 从 Q1 降级到 Q2"
            );
        } else {
            q2.offer(pcb);
        }
    }

    // ======== 状态查询接口（供 GUI 使用）========

    public Queue<PCB> getQ0Snapshot() {
        return new LinkedList<>(q0);
    }

    public Queue<PCB> getQ1Snapshot() {
        return new LinkedList<>(q1);
    }

    public Queue<PCB> getQ2Snapshot() {
        return new LinkedList<>(q2);
    }

    public Queue<PCB> getBlockedSnapshot() {
        return new LinkedList<>(blockedQueue);
    }

    public PCB getRunningProcess() {
        return runningProcess;
    }

    private void logEvent(SchedulerEventType type, String msg) {
        eventQueue.offer(new SchedulerEvent(type, msg));
    }

    public Queue<SchedulerEvent> getEventSnapshot() {
        return new LinkedList<>(eventQueue);
    }

    public void clearEvents() {
        eventQueue.clear();
    }

    public MemoryManager getMemoryManager() {
        return memoryManager;
    }





}
