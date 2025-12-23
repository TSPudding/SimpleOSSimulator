package os.simulation.memory;

import os.simulation.process.PCB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MemoryManager {

    private final List<PageFrame> frames;
    private final PageReplaceStrategy strategy;

    private int totalAccess = 0;
    private int hitCount = 0;

    public MemoryManager(int frameCount, PageReplaceStrategy strategy) {
        this.strategy = strategy;
        this.frames = new ArrayList<>();
        for (int i = 0; i < frameCount; i++) {
            frames.add(new PageFrame(i));
        }
    }

    /**
     * 访问一个页
     */
    public PageFault accessPage(PCB pcb, int pageNumber) {
        totalAccess++;

        for (PageFrame frame : frames) {
            if (!frame.isFree()
                    && frame.getOwner().getPid() == pcb.getPid()
                    && frame.getPageNumber() == pageNumber) {

                hitCount++;
                frame.access(pcb, pageNumber); // 更新访问时间
                return null; // 命中
            }
        }

        // 缺页：不立即装入
        return new PageFault(pcb, pageNumber, 2); // IO 时间 = 2 个时钟
    }

    public void handlePageFault(PageFault fault) {
        PageFrame target = findReplaceTarget();
        target.access(fault.getPcb(), fault.getPageNumber());
        // 将页面添加到进程的页表中
        fault.getPcb().addPage(fault.getPageNumber());
    }


    private PageFrame findReplaceTarget() {
        // 优先找空页框
        for (PageFrame frame : frames) {
            if (frame.isFree()) return frame;
        }

        // 否则按策略替换
        if (strategy == PageReplaceStrategy.FIFO) {
            return frames.get(0); // 简化 FIFO：最早装入
        }

        // LRU：最近最久未使用
        return frames.stream()
                .min(Comparator.comparingLong(PageFrame::getLastAccessTime))
                .orElse(frames.get(0));
    }

    public List<PageFrame> getFramesSnapshot() {
        return new ArrayList<>(frames);
    }

    public double getHitRate() {
        return totalAccess == 0 ? 0.0 : (double) hitCount / totalAccess;
    }

    public int getTotalAccess() {
        return totalAccess;
    }

    public int getHitCount() {
        return hitCount;
    }
}
