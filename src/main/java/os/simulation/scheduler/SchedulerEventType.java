package os.simulation.scheduler;

public enum SchedulerEventType {
    PROCESS_ARRIVE,      // 新进程进入系统
    PROCESS_RUN,         // 进程获得 CPU
    PROCESS_EXECUTE,     // 执行一条指令
    PROCESS_BLOCK,       // 进程阻塞
    PROCESS_WAKEUP,      // IO 完成
    PROCESS_FINISH,      // 进程结束
    PROCESS_DOWNGRADE,   // 队列降级
    CPU_IDLE              // CPU 空闲
}
