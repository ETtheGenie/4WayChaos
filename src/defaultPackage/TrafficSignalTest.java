package defaultPackage;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * JUnit 4 tests for fixed and adaptive traffic-signal state, congestion
 * switching, emergency priority, phase timing, direction permissions, and
 * invalid input.
 */
public class TrafficSignalTest
{
    /**
     * Creates an adaptive signal with chosen timing and queue threshold.
     *
     * @param minimum
     *            shortest green in seconds
     * @param maximum
     *            longest green in seconds
     * @param threshold
     *            opposing serviceable queue advantage to switch
     * @return a new adaptive controller
     */
    private TrafficSignal signal(int minimum, int maximum, int threshold)
    {
        return new TrafficSignal(
            SimulationOptions.builder().signalMode(SignalMode.ADAPTIVE)
                .minGreenSeconds(minimum).maxGreenSeconds(maximum)
                .queueSwitchThreshold(threshold).build());
    }


    /**
     * Creates a fixed signal with independent NS and EW durations.
     *
     * @param nsSeconds
     *            north/south green duration
     * @param ewSeconds
     *            east/west green duration
     * @return new fixed signal controller
     */
    private TrafficSignal fixedSignal(int nsSeconds, int ewSeconds)
    {
        return new TrafficSignal(
            SimulationOptions.builder().signalMode(SignalMode.FIXED)
                .fixedNSGreenSeconds(nsSeconds).fixedEWGreenSeconds(ewSeconds)
                .build());
    }


    /**
     * Updates a fresh signal through each second, inclusive.
     *
     * @param signal
     *            fresh signal controller
     * @param through
     *            last second to process
     * @param ns
     *            number of serviceable NS vehicles
     * @param ew
     *            number of serviceable EW vehicles
     * @param nsEmergency
     *            NS emergency request
     * @param ewEmergency
     *            EW emergency request
     */
    private void runThrough(
        TrafficSignal signal,
        int through,
        int ns,
        int ew,
        boolean nsEmergency,
        boolean ewEmergency)
    {
        for (int second = 0; second <= through; second++)
        {
            signal.updateForSecond(second, ns, ew, nsEmergency, ewEmergency);
        }
    }


    /**
     * Verifies an invalid input throws IllegalArgumentException.
     *
     * @param action
     *            action expected to fail
     */
    private void assertInvalid(Runnable action)
    {
        try
        {
            action.run();
            fail("Expected IllegalArgumentException.");
        }
        catch (IllegalArgumentException expected)
        {
            // Expected invalid-input rejection.
        }
    }


    /**
     * Rejects a missing immutable configuration.
     */
    @Test
    public void testConstructorRejectsNullOptions()
    {
        assertInvalid(() -> new TrafficSignal(null));
    }


    /**
     * Verifies initial phase, counters, and directions without an update.
     */
    @Test
    public void testInitialStateAndDirectionPermissions()
    {
        TrafficSignal signal = signal(10, 60, 3);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseStartSecond());
        assertEquals(0, signal.getPhaseSwitchCount());
        assertEquals(-1, signal.getLastUpdatedSecond());

        assertTrue(signal.allows(Direction.NORTH));
        assertTrue(signal.allows(Direction.SOUTH));
        assertFalse(signal.allows(Direction.EAST));
        assertFalse(signal.allows(Direction.WEST));
    }


    /**
     * Confirms a valid update at time zero does not change initial green.
     */
    @Test
    public void testFirstUpdateAtZero()
    {
        TrafficSignal signal = signal(10, 60, 3);

        signal.updateForSecond(0, 0, 100, false, true);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseStartSecond());
        assertEquals(0, signal.getLastUpdatedSecond());
        assertEquals(0, signal.getPhaseSwitchCount());
    }


    /**
     * Confirms congestion cannot cause a switch before minimum green.
     */
    @Test
    public void testMinimumGreenProtectsAgainstCongestion()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 9, 0, 100, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseSwitchCount());
    }


    /**
     * Confirms a queued emergency cannot break minimum green.
     */
    @Test
    public void testMinimumGreenProtectsAgainstEmergency()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 9, 50, 1, false, true);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseSwitchCount());
    }


    /**
     * Tests switching exactly at the minimum green boundary with demand.
     */
    @Test
    public void testCongestionSwitchAtMinimumBoundary()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 10, 1, 4, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        assertEquals(10, signal.getPhaseStartSecond());
        assertEquals(1, signal.getPhaseSwitchCount());
        assertFalse(signal.allows(Direction.NORTH));
        assertTrue(signal.allows(Direction.EAST));
    }


    /**
     * Tests that a queue advantage below the threshold does not switch.
     */
    @Test
    public void testQueueThresholdBelowBoundary()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 11, 1, 3, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseSwitchCount());
    }


    /**
     * Tests that the queue difference exactly meeting threshold switches.
     */
    @Test
    public void testQueueThresholdExactBoundary()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 9, 1, 3, false, false);
        signal.updateForSecond(10, 1, 4, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests idle-green yielding even if opposing demand is below threshold.
     */
    @Test
    public void testIdleCurrentPhaseYieldsToSingleOpposingVehicle()
    {
        TrafficSignal signal = signal(10, 60, 50);

        runThrough(signal, 10, 0, 1, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests equal zero demand is maintained until maximum green.
     */
    @Test
    public void testNoDemandHoldsPhaseUntilMaximum()
    {
        TrafficSignal signal = signal(10, 20, 3);

        runThrough(signal, 19, 0, 0, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseSwitchCount());

        signal.updateForSecond(20, 0, 0, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests serviceable current demand greater than opposing demand.
     */
    @Test
    public void testCurrentDemandWinsBelowMaximum()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 20, 20, 1, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests an opposing emergency request can override queue imbalance.
     */
    @Test
    public void testOpposingEmergencySwitchesAtMinimum()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 10, 100, 1, false, true);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        assertEquals(10, signal.getPhaseStartSecond());
        assertEquals(1, signal.getPhaseSwitchCount());
    }


    /**
     * Tests an emergency on the active green prevents congestion switching.
     */
    @Test
    public void testCurrentEmergencyKeepsGreenAgainstOpposingCongestion()
    {
        TrafficSignal signal = signal(10, 20, 3);

        runThrough(signal, 19, 1, 100, true, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(20, 1, 100, true, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests simultaneous emergency requests defer to maximum-green fairness.
     */
    @Test
    public void testConflictingEmergencyRequestsHoldUntilMaximum()
    {
        TrafficSignal signal = signal(10, 20, 3);

        runThrough(signal, 19, 1, 100, true, true);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(20, 1, 100, true, true);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests forced switching at maximum even without opposing demand.
     */
    @Test
    public void testMaximumGreenForcesSwitchWithoutOpposingDemand()
    {
        TrafficSignal signal = signal(5, 15, 3);

        runThrough(signal, 14, 10, 0, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(15, 10, 0, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        assertEquals(15, signal.getPhaseStartSecond());
    }


    /**
     * Tests minimum-green time is reestablished after every switch.
     */
    @Test
    public void testMinimumResetsAfterSwitch()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 10, 0, 10, false, false);
        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());

        for (int second = 11; second < 20; second++)
        {
            signal.updateForSecond(second, 10, 0, false, false);

            assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        }

        signal.updateForSecond(20, 10, 0, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(20, signal.getPhaseStartSecond());
        assertEquals(2, signal.getPhaseSwitchCount());
    }


    /**
     * Tests emergency priority when east-west is active.
     */
    @Test
    public void testNorthSouthEmergencyPriorityWhenEastWestActive()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 10, 0, 5, false, false);
        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());

        for (int second = 11; second < 20; second++)
        {
            signal.updateForSecond(second, 1, 100, true, false);
        }

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(20, 1, 100, true, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests a blocked approach with zero serviceable demand cannot induce a
     * switch.
     */
    @Test
    public void testNoPriorityFromBlockedApproach()
    {
        TrafficSignal signal = signal(10, 60, 3);

        runThrough(signal, 15, 3, 0, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
    }


    /**
     * Tests a configuration where minimum and maximum green are equal.
     */
    @Test
    public void testEqualMinimumMaximumSwitchesAtExactInterval()
    {
        TrafficSignal signal = signal(5, 5, 1);

        runThrough(signal, 4, 0, 0, false, false);
        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(5, 0, 0, false, false);
        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());

        for (int second = 6; second <= 10; second++)
        {
            signal.updateForSecond(second, 0, 0, false, false);
        }

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(2, signal.getPhaseSwitchCount());
    }


    /**
     * Tests negative, skipped, and repeated update times are rejected.
     */
    @Test
    public void testInvalidUpdateTimeOrder()
    {
        TrafficSignal signal = signal(10, 60, 3);

        assertInvalid(() -> signal.updateForSecond(-1, 1, 1, false, false));

        assertInvalid(() -> signal.updateForSecond(1, 1, 1, false, false));

        assertEquals(-1, signal.getLastUpdatedSecond());

        signal.updateForSecond(0, 1, 1, false, false);

        assertInvalid(() -> signal.updateForSecond(0, 1, 1, false, false));

        assertInvalid(() -> signal.updateForSecond(2, 1, 1, false, false));

        assertEquals(0, signal.getLastUpdatedSecond());

        signal.updateForSecond(1, 1, 1, false, false);

        assertEquals(1, signal.getLastUpdatedSecond());
    }


    /**
     * Tests invalid serviceable queues do not advance signal time.
     */
    @Test
    public void testNegativeQueueCountsRejectedWithoutMutation()
    {
        TrafficSignal signal = signal(10, 60, 3);

        assertInvalid(() -> signal.updateForSecond(0, -1, 1, false, false));

        assertInvalid(() -> signal.updateForSecond(0, 1, -1, false, false));

        assertEquals(-1, signal.getLastUpdatedSecond());
        assertEquals(0, signal.getPhaseSwitchCount());

        signal.updateForSecond(0, 0, 0, false, false);

        assertEquals(0, signal.getLastUpdatedSecond());
    }


    /**
     * Tests emergency requests without serviceable cars are rejected.
     */
    @Test
    public void testEmergencyWithoutServiceableQueueRejected()
    {
        TrafficSignal signal = signal(10, 60, 3);

        assertInvalid(() -> signal.updateForSecond(0, 0, 1, true, false));

        assertInvalid(() -> signal.updateForSecond(0, 1, 0, false, true));

        assertEquals(-1, signal.getLastUpdatedSecond());

        signal.updateForSecond(0, 1, 1, true, true);

        assertEquals(0, signal.getLastUpdatedSecond());
    }


    /**
     * Tests null directions cannot be passed to signal permission lookup.
     */
    @Test
    public void testAllowsRejectsNullDirection()
    {
        TrafficSignal signal = signal(10, 60, 3);

        assertInvalid(() -> signal.allows(null));
    }


    /**
     * Tests phase counters and timestamps across repeated maximum switches.
     */
    @Test
    public void testRepeatedMaximumSwitchesAndCounters()
    {
        TrafficSignal signal = signal(10, 20, 3);

        runThrough(signal, 60, 0, 0, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        assertEquals(60, signal.getPhaseStartSecond());
        assertEquals(3, signal.getPhaseSwitchCount());
        assertEquals(60, signal.getLastUpdatedSecond());

        assertFalse(signal.allows(Direction.NORTH));
        assertFalse(signal.allows(Direction.SOUTH));
        assertTrue(signal.allows(Direction.EAST));
        assertTrue(signal.allows(Direction.WEST));
    }


    /**
     * Stress-tests adaptive timing invariants for 7200 seconds.
     */
    @Test
    public void testLongRunRespectsMinAndMaxGreen()
    {
        TrafficSignal signal = signal(5, 37, 3);

        int lastStart = 0;
        int changes = 0;

        for (int t = 0; t < 7200; t++)
        {
            int ns = t % 79 < 37 ? 100 : 1;
            int ew = t % 79 < 37 ? 1 : 100;

            signal.updateForSecond(t, ns, ew, false, false);

            if (signal.getPhaseStartSecond() != lastStart)
            {
                int interval = signal.getPhaseStartSecond() - lastStart;

                assertTrue(
                    "Phase shorter than minimum at t=" + t,
                    interval >= 5);

                assertTrue(
                    "Phase longer than maximum at t=" + t,
                    interval <= 37);

                changes++;
                lastStart = signal.getPhaseStartSecond();
            }
        }

        assertTrue(changes > 0);
        assertEquals(changes, signal.getPhaseSwitchCount());
        assertTrue(7199 - lastStart < 37);
    }

    // ------------------------------------------------------------
    // Fixed signal strategy tests
    // ------------------------------------------------------------


    /**
     * Verifies fixed mode starts with NS green and zero switches.
     */
    @Test
    public void testFixedInitialState()
    {
        TrafficSignal signal = fixedSignal(30, 45);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(0, signal.getPhaseStartSecond());
        assertEquals(0, signal.getPhaseSwitchCount());
        assertEquals(-1, signal.getLastUpdatedSecond());

        assertTrue(signal.allows(Direction.NORTH));
        assertTrue(signal.allows(Direction.SOUTH));
        assertFalse(signal.allows(Direction.EAST));
        assertFalse(signal.allows(Direction.WEST));
    }


    /**
     * Verifies unequal fixed durations and exact phase boundaries.
     */
    @Test
    public void testFixedUnequalDurations()
    {
        TrafficSignal signal = fixedSignal(30, 45);

        runThrough(signal, 29, 0, 0, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(30, 0, 0, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        assertEquals(30, signal.getPhaseStartSecond());
        assertEquals(1, signal.getPhaseSwitchCount());

        for (int t = 31; t < 75; t++)
        {
            signal.updateForSecond(t, 0, 0, false, false);

            assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        }

        signal.updateForSecond(75, 0, 0, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
        assertEquals(75, signal.getPhaseStartSecond());
        assertEquals(2, signal.getPhaseSwitchCount());
    }


    /**
     * Verifies congestion and idle queues do not alter fixed timing.
     */
    @Test
    public void testFixedIgnoresQueueDemand()
    {
        TrafficSignal signal = fixedSignal(30, 45);

        runThrough(signal, 29, 0, 1000, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(30, 1000, 0, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());

        for (int t = 31; t < 75; t++)
        {
            signal.updateForSecond(t, 1000, 0, false, false);

            assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        }

        signal.updateForSecond(75, 0, 1000, false, false);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
    }


    /**
     * Verifies emergency requests cannot shorten or extend fixed green.
     */
    @Test
    public void testFixedIgnoresEmergencyRequests()
    {
        TrafficSignal signal = fixedSignal(30, 45);

        runThrough(signal, 29, 1, 1, false, true);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(30, 1, 1, true, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());

        for (int t = 31; t < 75; t++)
        {
            signal.updateForSecond(t, 1, 1, true, false);

            assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        }

        signal.updateForSecond(75, 1, 1, false, true);

        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());
    }


    /**
     * Verifies rejected fixed-mode updates do not mutate signal state.
     */
    @Test
    public void testFixedInvalidInputWithoutMutation()
    {
        TrafficSignal signal = fixedSignal(5, 10);

        runThrough(signal, 4, 0, 0, false, false);

        assertInvalid(() -> signal.updateForSecond(4, 0, 0, false, false));

        assertInvalid(() -> signal.updateForSecond(6, 0, 0, false, false));

        assertInvalid(() -> signal.updateForSecond(5, -1, 0, false, false));

        assertInvalid(() -> signal.updateForSecond(5, 0, -1, false, false));

        assertInvalid(() -> signal.updateForSecond(5, 0, 1, true, false));

        assertInvalid(() -> signal.updateForSecond(5, 1, 0, false, true));

        assertInvalid(() -> signal.allows(null));

        assertEquals(4, signal.getLastUpdatedSecond());
        assertEquals(0, signal.getPhaseSwitchCount());
        assertEquals(0, signal.getPhaseStartSecond());
        assertEquals(SignalPhase.NS_GREEN, signal.getCurrentPhase());

        signal.updateForSecond(5, 0, 0, false, false);

        assertEquals(SignalPhase.EW_GREEN, signal.getCurrentPhase());
        assertEquals(1, signal.getPhaseSwitchCount());
    }


    /**
     * Checks fixed schedules against an independent modulo formula. Tests five
     * duration combinations over 7200 seconds each.
     */
    @Test
    public void testFixedLongRunMatchesMathematicalSchedule()
    {
        int[][] durations =
            { { 5, 5 }, { 30, 45 }, { 5, 120 }, { 120, 5 }, { 120, 120 } };

        for (int[] pair : durations)
        {
            int ns = pair[0];
            int cycle = ns + pair[1];

            TrafficSignal signal = fixedSignal(ns, pair[1]);

            for (int t = 0; t < 7200; t++)
            {
                signal.updateForSecond(
                    t,
                    1 + t % 71,
                    1 + t % 43,
                    t % 3 == 0,
                    t % 5 == 0);

                boolean nsGreen = t % cycle < ns;

                assertEquals(
                    nsGreen ? SignalPhase.NS_GREEN : SignalPhase.EW_GREEN,
                    signal.getCurrentPhase());

                assertEquals(
                    t / cycle * cycle + (nsGreen ? 0 : ns),
                    signal.getPhaseStartSecond());

                assertEquals(
                    2 * (t / cycle) + (nsGreen ? 0 : 1),
                    signal.getPhaseSwitchCount());

                assertEquals(t, signal.getLastUpdatedSecond());

                assertEquals(nsGreen, signal.allows(Direction.NORTH));
                assertEquals(nsGreen, signal.allows(Direction.SOUTH));
                assertEquals(!nsGreen, signal.allows(Direction.EAST));
                assertEquals(!nsGreen, signal.allows(Direction.WEST));
            }
        }
    }
}
