package os.simulation.memory;

import os.simulation.process.PCB;

public class PageFrame {
    private final int frameId;
    private PCB owner;          // 当前拥有该页的进程
    private int pageNumber;     // 对应页号
    private boolean free;       // 页框是否空闲
    private long lastAccessTime;

    public PageFrame(int frameId) {
        this.frameId = frameId;
        this.free = true;
    }

    public void access(PCB owner, int pageNumber) {
        this.owner = owner;
        this.pageNumber = pageNumber;
        this.free = false;
        this.lastAccessTime = System.currentTimeMillis();
    }

    public long getLastAccessTime() {
        return lastAccessTime;
    }

    public int getFrameId() {
        return frameId;
    }

    public PCB getOwner() {
        return owner;
    }

    public void setOwner(PCB owner) {
        this.owner = owner;
        this.free = (owner == null);
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public boolean isFree() {
        return free;
    }

    public void setFree(boolean free) {
        this.free = free;
        if (free) {
            this.owner = null;
            this.pageNumber = -1;
        }
    }

    public void clear() {
        this.owner = null;
        this.pageNumber = -1;
        this.free = true;
        this.lastAccessTime = 0;
    }

    @Override
    public String toString() {
        if (free) return "[空]";
        return "[P" + owner.getPid() + " 页" + pageNumber + "]";
    }
}
