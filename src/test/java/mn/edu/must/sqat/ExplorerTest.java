package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExplorerTest {

    private static final String[] EVENTS = {
        "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
    };
    private static final int[] INITIAL_GUMBALLS = { 0, 1, 3 };
    private static final int MAX_DEPTH = 5;

    private int totalChecked = 0;
    private int violations = 0;
    private String shortestCounterexample = null;

    @Test
    void exploreBoundedModel() {
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int init : INITIAL_GUMBALLS) {
                explore(depth, init, new ArrayList<>());
            }
        }

        System.out.println("Checked sequences: " + totalChecked);
        System.out.println("Violations found: " + violations);
        if (shortestCounterexample != null) {
            System.out.println("Shortest counterexample: " + shortestCounterexample);
        }

        assertEquals(0, violations,
            "Invariant violation(s) found! Shortest: " + shortestCounterexample);
    }

    private void explore(int remainingDepth, int initGumballs, List<String> sequence) {
        if (remainingDepth == 0) {
            totalChecked++;
            GumballMachine m = new GumballMachine(initGumballs);
            for (String event : sequence) {
                apply(m, event);
            }
            String violated = checkInvariants(m);
            if (violated != null) {
                violations++;
                if (shortestCounterexample == null) {
                    shortestCounterexample = "initialGumballs=" + initGumballs
                        + ", sequence=" + sequence
                        + ", violated=" + violated
                        + " (state=" + m.getState()
                        + ", hasCoin=" + m.hasCoin()
                        + ", gumballs=" + m.getGumballs() + ")";
                }
            }
            return;
        }

        for (String event : EVENTS) {
            sequence.add(event);
            explore(remainingDepth - 1, initGumballs, sequence);
            sequence.remove(sequence.size() - 1);
        }
    }

    private void apply(GumballMachine m, String event) {
        switch (event) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin"  -> m.ejectCoin();
            case "turnCrank"  -> m.turnCrank();
            case "refill(2)"  -> m.refill(2);
            default -> throw new IllegalArgumentException("Unknown event: " + event);
        }
    }

    private String checkInvariants(GumballMachine m) {
        if (m.getGumballs() < 0) {
            return "I1 (gumballs >= 0)";
        }
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) {
            return "I2 (state == SOLD_OUT <=> gumballs == 0)";
        }
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) {
            return "I3 (hasCoin == true <=> state == READY)";
        }
        return null;
    }
}
