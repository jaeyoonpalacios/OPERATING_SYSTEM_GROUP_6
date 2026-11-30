package sstf;

import java.util.ArrayList;
import java.util.List;


/** Owner: Dela Cruz, Jerome Antonio P. */

public final class SstfResult {

    private final int initialHead;
    private final int requestCount;
    private final List<SstfStep> steps = new ArrayList<>();
    private int position;
    private int totalMovement;
    private double averageSeek;

    SstfResult(int initialHead, int requestCount) {
        this.initialHead = initialHead;
        this.requestCount = requestCount;
        position = initialHead;
    }

    void addStep(int cylinder) {
        steps.add(new SstfStep(position, cylinder));
        totalMovement += Math.abs(cylinder - position);
        position = cylinder;
    }

    SstfResult finish() {
        averageSeek = requestCount == 0 ? 0.0 : (double) totalMovement / requestCount;
        return this;
    }

    public int getInitialHead() {
        return initialHead;
    }

    public List<SstfStep> getSteps() {
        return steps;
    }

    public int getTotalMovement() {
        return totalMovement;
    }

    public double getAverageSeek() {
        return averageSeek;
    }

    public List<Integer> getPath() {
        List<Integer> path = new ArrayList<>();
        path.add(initialHead);
        for (SstfStep step : steps) {
            path.add(step.getTo());
        }
        return path;
    }
}
