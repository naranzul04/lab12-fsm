package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import mn.edu.must.sqat.GumballMachine.State;

/**
 * Шилжилтийн 100% хамралт: шилжилт бүрд нэг тест.
 * Бэлтгэл нь богино, assert нь очих төлөв, буцаах утга, үлдэгдэл, dispensed,
 * hasCoin.
 */
class GumballMachineTest {

    private static GumballMachine ready(int gumballs) {
        GumballMachine machine = new GumballMachine(gumballs);
        assertTrue(machine.insertCoin());
        assertEquals(State.READY, machine.getState());
        return machine;
    }

    @Test
    void newMachine_nGreaterThanZero_goesToIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void newMachine_nEqualsZero_goesToSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idle_insertCoin_goesToReady() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertEquals(State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idle_ejectCoin_staysIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.ejectCoin());
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idle_turnCrank_staysIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.turnCrank());
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idle_refillPositive_staysIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.refill(2));
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void ready_insertCoin_staysReady() {
        GumballMachine machine = ready(3);
        assertFalse(machine.insertCoin());
        assertEquals(State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void ready_ejectCoin_goesToIdle() {
        GumballMachine machine = ready(3);
        assertTrue(machine.ejectCoin());
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void ready_turnCrank_gumballsGreaterThanOne_goesToIdle() {
        GumballMachine machine = ready(3);
        assertTrue(machine.turnCrank());
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void ready_turnCrank_gumballsEqualsOne_goesToSoldOut() {
        GumballMachine machine = ready(1);
        assertTrue(machine.turnCrank());
        assertEquals(State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }

    @Test
    void ready_refillPositive_staysReady() {
        GumballMachine machine = ready(3);
        assertTrue(machine.refill(2));
        assertEquals(State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOut_insertCoin_staysSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertEquals(State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOut_ejectCoin_staysSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertEquals(State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOut_turnCrank_staysSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertEquals(State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOut_refillPositive_goesToIdle() {
        GumballMachine machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void anyState_refillNonPositive_unchanged() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.refill(0));
        assertFalse(machine.refill(-1));
        assertEquals(State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void regression_initialOne_insertCoinThenTurnCrank_clearsHasCoin() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertEquals(State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }
}