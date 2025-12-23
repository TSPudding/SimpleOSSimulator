package os.simulation.process;

/**
 * 进程状态（五态 + 挂起预留）
 */
public enum ProcessState {

    NEW,                // 新建
    READY,              // 就绪
    RUNNING,            // 运行
    BLOCKED,            // 阻塞
    SUSPENDED_READY,    // 挂起就绪（预留）
    SUSPENDED_BLOCKED,  // 挂起阻塞（预留）
    FINISHED            // 完成
}
