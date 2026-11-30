package sstf;

import java.util.ArrayList;
import java.util.List;


/** Owner: Dela Cruz, Jerome Antonio P. */

public final class SstfScheduler {

    public String getName() {
        return "Shortest Seek Time First (SSTF)";
    }

    public SstfResult schedule(List<Integer> requests, int initialHead) {
        List<Integer> pending = new ArrayList<>(requests);
        SstfResult result = new SstfResult(initialHead, requests.size());
        int head = initialHead;

        while (!pending.isEmpty()) {
            int nearestIndex = 0;
            int shortestDistance = Math.abs(head - pending.get(0));
            for (int i = 1; i < pending.size(); i++) {
                int distance = Math.abs(head - pending.get(i));
                if (distance < shortestDistance
                        || (distance == shortestDistance
                        && pending.get(i) < pending.get(nearestIndex))) {
                    nearestIndex = i;
                    shortestDistance = distance;
                }
            }

            head = pending.remove(nearestIndex);
            result.addStep(head);
        }
        return result.finish();
    }
}
