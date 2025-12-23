package os.simulation.scheduler;

public class SchedulerEvent {

    private final SchedulerEventType type;
    private final String message;

    public SchedulerEvent(SchedulerEventType type, String message) {
        this.type = type;
        this.message = message;
    }

    public SchedulerEventType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return message;
    }
}
