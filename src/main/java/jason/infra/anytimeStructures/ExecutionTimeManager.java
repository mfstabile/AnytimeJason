package jason.infra.anytimeStructures;

import java.util.HashMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ExecutionTimeManager {

    private long senseMaximumAllocation = 0;
    private long messageMaximumAllocation = 0;
    private long deliberateMaximumAllocation = 0;
    private long actMaximumAllocation = 0;

    private long senseMinimumAllocation = 0;
    private long messageMinimumAllocation = 0;
    private long deliberateMinimumAllocation = 0;
    private long actMinimumAllocation = 0;
    private int  maximumIterations=500;

    private long senseCurrentAllocation = 0;
    private long messageCurrentAllocation = 0;
    private long deliberateCurrentAllocation = 0;
    private long actCurrentAllocation = 0;

    private ReentrantLock senseLock = new ReentrantLock();
    private Condition isSenseFinished = senseLock.newCondition();

    private ReentrantLock messageLock = new ReentrantLock();
    private Condition isMessageFinished = messageLock.newCondition();

    public ReentrantLock deliberateLock = new ReentrantLock();
    private Condition isDeliberateFinished = deliberateLock.newCondition();

    private ReentrantLock actLock = new ReentrantLock();
    private Condition isActFinished = actLock.newCondition();

    public ExecutionTimeManager(HashMap<String, Long> allocationTime) {
        this.senseMaximumAllocation = allocationTime.get("perception");
        this.messageMaximumAllocation = allocationTime.get("message");
        this.deliberateMaximumAllocation = allocationTime.get("deliberation");
        this.actMaximumAllocation = allocationTime.get("action");

        this.senseCurrentAllocation = allocationTime.get("perception");
        this.messageCurrentAllocation = allocationTime.get("message");
        this.deliberateCurrentAllocation = allocationTime.get("deliberation");
        this.actCurrentAllocation = allocationTime.get("action");
    }

    public void lock(Component component) throws InterruptedException {
        switch (component) {
            case SENSE:
//                return senseLock.tryLock(1000, TimeUnit.NANOSECONDS);
                senseLock.lock();
                return;
            case MESSAGE:
                messageLock.lock();
                return;
            case DELIBERATE:
                deliberateLock.lock();
                return;
            case ACT:
                actLock.lock();
                return;
            default:
                throw new EnumConstantNotPresentException(Component.class, "Component " + component + " does not exists.");
        }
    }

    public Condition getCondition(Component component){
        switch (component) {
            case SENSE:
                return isSenseFinished;
            case MESSAGE:
                return isMessageFinished;
            case DELIBERATE:
                return isDeliberateFinished;
            case ACT:
                return isActFinished;
            default:
                throw new EnumConstantNotPresentException(Component.class, "Component " + component + " does not exists.");
        }
    }

    public void unlock(Component component) {
        switch (component) {
            case SENSE:
                if(senseLock.isHeldByCurrentThread())
                    senseLock.unlock();
                break;
            case MESSAGE:
                if(messageLock.isHeldByCurrentThread())
                    messageLock.unlock();
                break;
            case DELIBERATE:
                if(deliberateLock.isHeldByCurrentThread())
                    deliberateLock.unlock();
                break;
            case ACT:
                if(actLock.isHeldByCurrentThread())
                    actLock.unlock();
                break;
            default:
                throw new EnumConstantNotPresentException(Component.class, "Component " + component + " does not exists.");
        }
    }

    public long getSenseMinimumAllocation() {
        return senseMinimumAllocation;
    }

    public long getMessageMinimumAllocation() {
        return messageMinimumAllocation;
    }

    public long getDeliberateMinimumAllocation() {
        return deliberateMinimumAllocation;
    }

    public long getActMinimumAllocation() {
        return actMinimumAllocation;
    }

    public long getSenseCurrentAllocation() {
//        System.out.println("sense remaining: "+senseCurrentAllocation);
        return senseCurrentAllocation;
    }

    public long getMessageCurrentAllocation() {
        return messageCurrentAllocation;
    }

    public long getDeliberateCurrentAllocation() {
        return deliberateCurrentAllocation;
    }

    public long getActCurrentAllocation() {
        return actCurrentAllocation;
    }

    public void resetTimes() {
        senseCurrentAllocation = senseMaximumAllocation;
        messageCurrentAllocation = messageMaximumAllocation;
        deliberateCurrentAllocation = deliberateMaximumAllocation;
        actCurrentAllocation = actMaximumAllocation;

        senseMinimumAllocation = senseMaximumAllocation / maximumIterations;
        messageMinimumAllocation = messageMaximumAllocation / maximumIterations;
        deliberateMinimumAllocation = deliberateMaximumAllocation / maximumIterations;
        actMinimumAllocation = actMaximumAllocation / maximumIterations;
    }

    public void deduceTime(Component component, long time) {
//        if (time <= 0) System.out.println("deducing 0");
        switch (component) {
            case SENSE:
                senseCurrentAllocation -= time;
                if (senseCurrentAllocation < 0) senseCurrentAllocation = 0;
                break;
            case MESSAGE:
                messageCurrentAllocation -= time;
                if (messageCurrentAllocation < 0) messageCurrentAllocation = 0;
                break;
            case DELIBERATE:
                deliberateCurrentAllocation -= time;
                if (deliberateCurrentAllocation < 0) deliberateCurrentAllocation = 0;
                break;
            case ACT:
                actCurrentAllocation -= time;
                if (actCurrentAllocation < 0) actCurrentAllocation = 0;
                break;
            default:
                throw new EnumConstantNotPresentException(Component.class, "Component " + component + " does not exists.");
        }
    }

    public void endTime(Component component) {
        switch (component) {
            case SENSE:
//                System.out.println("Ending sense time");
                senseCurrentAllocation = 0;
                break;
            case MESSAGE:
                messageCurrentAllocation = 0;
                break;
            case DELIBERATE:
                deliberateCurrentAllocation = 0;
                break;
            case ACT:
                actCurrentAllocation = 0;
                break;
            default:
                throw new EnumConstantNotPresentException(Component.class, "Component " + component + " does not exists.");
        }
    }
    public boolean hasTime(Component component) {
        switch (component) {
            case SENSE:
                return senseCurrentAllocation > 0;
            case MESSAGE:
                return messageCurrentAllocation > 0;
            case DELIBERATE:
                return deliberateCurrentAllocation > 0;
            case ACT:
                return actCurrentAllocation > 0;
            default:
                throw new EnumConstantNotPresentException(Component.class, "Component " + component + " does not exists.");
        }
    }

    private int i = 100;

    public boolean doNewCycle(){
        return hasTime(Component.SENSE) || hasTime(Component.MESSAGE) || hasTime(Component.DELIBERATE) || hasTime(Component.ACT);
    }

    public void printStatus(){
        System.out.println("sense "+senseCurrentAllocation);
        System.out.println("message "+messageCurrentAllocation);
        System.out.println("deliberate "+deliberateCurrentAllocation);
        System.out.println("act "+actCurrentAllocation);
    }
}
