package os.simulation.process;

import java.util.Queue;
import java.util.LinkedList;
import java.util.HashSet;
import java.util.Set;

public class PCB {
    private final Set<Integer> pageTable = new HashSet<>();

    private final int pid;                  // 进程ID
    private ProcessState state;              // 当前状态
    private int priority;                    // 优先级
    private final Queue<Instruction> instructions; // 指令队列
    private int queueLevel;                 // 当前所在的反馈队列级别：0 / 1 / 2


    public PCB(int pid, int priority) {
        this.pid = pid;
        this.priority = priority;
        this.state = ProcessState.READY;
        this.instructions = new LinkedList<>();
        this.queueLevel = 0; // 新进程默认进入 Q0

    }

    // ===== 指令相关 =====
    public void addInstruction(Instruction instr) {
        instructions.offer(instr);
    }

    public Instruction nextInstruction() {
        return instructions.poll();
    }

    public boolean hasMoreInstructions() {
        return !instructions.isEmpty();
    }

    // ===== Getter / Setter =====
    public int getPid() {
        return pid;
    }

    public ProcessState getState() {
        return state;
    }

    public void setState(ProcessState state) {
        this.state = state;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getQueueLevel() {
        return queueLevel;
    }

    public void setQueueLevel(int queueLevel) {
        this.queueLevel = queueLevel;
    }

    public boolean hasPage(int pageNumber) {
        return pageTable.contains(pageNumber);
    }

    public void addPage(int pageNumber) {
        pageTable.add(pageNumber);
    }

    public void removePage(int pageNumber) {
        pageTable.remove(pageNumber);
    }


    @Override
    public String toString() {
        return "PCB{" +
                "pid=" + pid +
                ", state=" + state +
                ", priority=" + priority +
                ", remainingInstructions=" + instructions.size() +
                '}';
    }
}
