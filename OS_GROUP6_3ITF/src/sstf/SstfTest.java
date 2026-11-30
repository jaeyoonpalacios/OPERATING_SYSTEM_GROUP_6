package sstf;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;


/** Owner: Dela Cruz, Jerome Antonio P. */

public final class SstfTest {

    private static int failures;

    private SstfTest() {
    }

    public static void main(String[] args) {
        SstfScheduler scheduler = new SstfScheduler();
        check("facilitator practice set",
                "Seek sequence: 50 -> 43 -> 24 -> 16 -> 82 -> 140 -> 170 -> 190\n"
                        + "Head movement per step:\n"
                        + "50 -> 43 = 7\n"
                        + "43 -> 24 = 19\n"
                        + "24 -> 16 = 8\n"
                        + "16 -> 82 = 66\n"
                        + "82 -> 140 = 58\n"
                        + "140 -> 170 = 30\n"
                        + "170 -> 190 = 20\n"
                        + "Total head movement = 208 cylinders\n"
                        + "Average seek distance = 208 / 7 = 29.71 cylinders per request",
                describePracticeResult(scheduler.schedule(
                        Arrays.asList(82, 170, 43, 140, 24, 16, 190), 50)));
        check("equal seek tie chooses lower cylinder", "[50, 40, 60]|30|15.00|[10, 20]",
                describe(scheduler.schedule(Arrays.asList(60, 40), 50)));
        check("duplicates and head boundary", "[0, 0, 0, 50, 199]|199|49.75"
                        + "|[0, 0, 50, 149]",
                describe(scheduler.schedule(Arrays.asList(0, 0, 199, 50), 0)));
        check("request at initial head", "[50, 50, 80]|30|15.00|[0, 30]",
                describe(scheduler.schedule(Arrays.asList(50, 80), 50)));
        System.out.println("Failures: " + failures);
        if (failures != 0) {
            System.exit(1);
        }
    }

    private static String describe(SstfResult result) {
        List<Integer> movements = result.getSteps().stream()
                .map(step -> step.getMovement()).collect(Collectors.toList());
        return result.getPath() + "|" + result.getTotalMovement() + "|"
                + String.format(Locale.ROOT, "%.2f", result.getAverageSeek()) + "|" + movements;
    }

    private static String describePracticeResult(SstfResult result) {
        StringBuilder output = new StringBuilder("Seek sequence: ");
        List<Integer> path = result.getPath();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) {
                output.append(" -> ");
            }
            output.append(path.get(i));
        }
        output.append("\nHead movement per step:\n");
        for (SstfStep step : result.getSteps()) {
            output.append(step.getFrom()).append(" -> ").append(step.getTo())
                    .append(" = ").append(step.getMovement()).append('\n');
        }
        output.append("Total head movement = ").append(result.getTotalMovement())
                .append(" cylinders\n");
        output.append(String.format(Locale.ROOT,
                "Average seek distance = %d / %d = %.2f cylinders per request",
                result.getTotalMovement(), result.getSteps().size(), result.getAverageSeek()));
        return output.toString();
    }

    private static void check(String name, String expected, String actual) {
        boolean passed = expected.equals(actual);
        System.out.println((passed ? "PASS " : "FAIL ") + name);
        System.out.println("  expected: " + expected);
        System.out.println("  actual:   " + actual);
        if (!passed) {
            failures++;
        }
    }
}
