import java.util.ArrayList;

/**
 * Group 9 - SSTF Disk Scheduling
 * Contains the SSTF algorithm only. The GUI is handled by Main.java.
 */
public class SSTFScheduler {

    // Returns the initial head position followed by the order of serviced requests.
    public static ArrayList<Integer> solve(ArrayList<Integer> requests, int initialHead) {
        ArrayList<Integer> pendingRequests = new ArrayList<>(requests);
        ArrayList<Integer> seekSequence = new ArrayList<>();

        int head = initialHead;
        seekSequence.add(head);

        // Keep selecting requests until none are left.
        while (!pendingRequests.isEmpty()) {
            int nearestIndex = 0;
            int shortestDistance = Math.abs(head - pendingRequests.get(0));

            // Find the request closest to the current head position.
            for (int i = 1; i < pendingRequests.size(); i++) {
                int distance = Math.abs(head - pendingRequests.get(i));

                // If distances are equal, choose the lower cylinder number.
                if (distance < shortestDistance
                        || (distance == shortestDistance
                        && pendingRequests.get(i) < pendingRequests.get(nearestIndex))) {
                    nearestIndex = i;
                    shortestDistance = distance;
                }
            }

            // Remove the selected request so it cannot be selected again.
            head = pendingRequests.remove(nearestIndex);
            seekSequence.add(head);
        }

        return seekSequence;
    }
}
