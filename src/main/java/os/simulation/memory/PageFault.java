package os.simulation.memory;

import os.simulation.process.PCB;

public class PageFault {

    private final PCB pcb;
    private final int pageNumber;
    private int remainTime; // 调页剩余时间

    public PageFault(PCB pcb, int pageNumber, int ioTime) {
        this.pcb = pcb;
        this.pageNumber = pageNumber;
        this.remainTime = ioTime;
    }

    public void tick() {
        remainTime--;
    }

    public boolean isFinished() {
        return remainTime <= 0;
    }

    public PCB getPcb() {
        return pcb;
    }

    public int getPageNumber() {
        return pageNumber;
    }
}
