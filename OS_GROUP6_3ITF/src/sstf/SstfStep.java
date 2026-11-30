package sstf;


/** Owner: Dela Cruz, Jerome Antonio P. */

public final class SstfStep {
    private final int from;
    private final int to;

    SstfStep(int from, int to) {
        this.from = from;
        this.to = to;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public int getMovement() {
        return Math.abs(to - from);
    }

}
