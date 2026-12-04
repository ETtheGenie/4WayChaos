package defaultPackage;

import static org.junit.Assert.*;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

/**
 * JUnit 4 tests for SimulationResults, including conservation, emergency
 * subsets, signal strategies, incident counts, queue statistics, and
 * immutability.
 */
public class SimulationResultsTest
{
    /**
     * Mutable test fixture used to construct immutable reports with individual
     * settings modified for validation tests.
     */
    private static final class ReportInput
    {
        SignalMode mode = SignalMode.ADAPTIVE;

        int duration = 120;
        int arrived = 20;
        int completed = 11;
        int crossing = 2;

        Double averageWait = 6.5;

        Map<Direction, Integer> finalQueues = ints(3, 2, 1, 1);
        Map<Direction, Double> averageQueues = doubles(1.5, 1.0, 0.5, 0.5);
        Map<Direction, Integer> maximumQueues = ints(4, 3, 2, 2);

        int emergencyArrived = 6;
        int emergencyCompleted = 4;

        Double emergencyAverageWait = 5.25;

        int accidents = 2;
        int slowdowns = 3;
        int switches = 5;

        /**
         * Constructs a report using the current fixture values.
         *
         * @return immutable simulation results
         */
        SimulationResults build()
        {
            return new SimulationResults(
                duration,
                arrived,
                completed,
                crossing,
                averageWait,
                finalQueues,
                averageQueues,
                maximumQueues,
                emergencyArrived,
                emergencyCompleted,
                emergencyAverageWait,
                accidents,
                slowdowns,
                switches,
                mode);
        }
    }

    /**
     * Builds a map of integer queue lengths.
     *
     * @param north
     *            north value
     * @param south
     *            south value
     * @param east
     *            east value
     * @param west
     *            west value
     * @return mutable map containing all directions
     */
    private static
        Map<Direction, Integer>
        ints(int north, int south, int east, int west)
    {
        EnumMap<Direction, Integer> map = new EnumMap<>(Direction.class);

        map.put(Direction.NORTH, north);
        map.put(Direction.SOUTH, south);
        map.put(Direction.EAST, east);
        map.put(Direction.WEST, west);

        return map;
    }


    /**
     * Builds a map of average queue lengths.
     *
     * @param north
     *            north average
     * @param south
     *            south average
     * @param east
     *            east average
     * @param west
     *            west average
     * @return mutable map containing all directions
     */
    private static
        Map<Direction, Double>
        doubles(double north, double south, double east, double west)
    {
        EnumMap<Direction, Double> map = new EnumMap<>(Direction.class);

        map.put(Direction.NORTH, north);
        map.put(Direction.SOUTH, south);
        map.put(Direction.EAST, east);
        map.put(Direction.WEST, west);

        return map;
    }


    /**
     * Creates a valid populated report fixture.
     *
     * @return populated report inputs
     */
    private ReportInput populated()
    {
        return new ReportInput();
    }


    /**
     * Creates a valid report fixture without traffic.
     *
     * @return empty report inputs
     */
    private ReportInput empty()
    {
        ReportInput input = populated();

        input.arrived = 0;
        input.completed = 0;
        input.crossing = 0;
        input.averageWait = null;

        input.finalQueues = ints(0, 0, 0, 0);
        input.averageQueues = doubles(0, 0, 0, 0);
        input.maximumQueues = ints(0, 0, 0, 0);

        input.emergencyArrived = 0;
        input.emergencyCompleted = 0;
        input.emergencyAverageWait = null;

        input.accidents = 0;
        input.slowdowns = 0;
        input.switches = 0;

        return input;
    }


    /**
     * Confirms an operation rejects invalid report data.
     *
     * @param action
     *            operation expected to throw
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
            // Expected validation failure.
        }
    }


    /**
     * Confirms a candidate report fixture is invalid.
     *
     * @param input
     *            invalid report inputs
     */
    private void assertInvalidBuild(ReportInput input)
    {
        assertInvalid(() -> input.build());
    }


    /**
     * Verifies all getters using a populated report.
     */
    @Test
    public void testPopulatedResultsAndAllGetters()
    {
        SimulationResults result = populated().build();

        assertEquals(SignalMode.ADAPTIVE, result.getSignalMode());

        assertEquals(120, result.getDurationSeconds());
        assertEquals(20, result.getTotalArrived());
        assertEquals(11, result.getTotalCompleted());
        assertEquals(7, result.getWaitingCount());
        assertEquals(2, result.getCrossingCount());

        assertEquals(6.5, result.getAverageWaitingTimeSeconds(), 0.000001);

        assertEquals(6, result.getTotalEmergencyArrived());
        assertEquals(4, result.getTotalEmergencyCompleted());
        assertEquals(2, result.getEmergencyUnfinishedCount());

        assertEquals(
            5.25,
            result.getAverageEmergencyWaitingTimeSeconds(),
            0.000001);

        assertEquals(2, result.getTotalAccidents());
        assertEquals(3, result.getTotalSlowdowns());
        assertEquals(5, result.getPhaseSwitchCount());

        assertEquals(4, result.getFinalQueueLengths().size());
        assertEquals(4, result.getAverageQueueLengths().size());
        assertEquals(4, result.getMaximumQueueLengths().size());

        assertEquals(3, result.getFinalQueueLength(Direction.NORTH));
        assertEquals(2, result.getFinalQueueLength(Direction.SOUTH));
        assertEquals(1, result.getFinalQueueLength(Direction.EAST));
        assertEquals(1, result.getFinalQueueLength(Direction.WEST));

        assertEquals(1.5, result.getAverageQueueLength(Direction.NORTH), 0.0);
        assertEquals(1.0, result.getAverageQueueLength(Direction.SOUTH), 0.0);
        assertEquals(0.5, result.getAverageQueueLength(Direction.EAST), 0.0);
        assertEquals(0.5, result.getAverageQueueLength(Direction.WEST), 0.0);

        assertEquals(4, result.getMaximumQueueLength(Direction.NORTH));
        assertEquals(3, result.getMaximumQueueLength(Direction.SOUTH));
        assertEquals(2, result.getMaximumQueueLength(Direction.EAST));
        assertEquals(2, result.getMaximumQueueLength(Direction.WEST));
    }


    /**
     * Tests empty results and undefined waiting-time averages.
     */
    @Test
    public void testEmptyResults()
    {
        SimulationResults result = empty().build();

        assertEquals(0, result.getTotalArrived());
        assertEquals(0, result.getTotalCompleted());
        assertEquals(0, result.getWaitingCount());
        assertEquals(0, result.getCrossingCount());
        assertEquals(0, result.getEmergencyUnfinishedCount());

        assertNull(result.getAverageWaitingTimeSeconds());
        assertNull(result.getAverageEmergencyWaitingTimeSeconds());

        assertEquals(0, result.getTotalAccidents());
        assertEquals(0, result.getTotalSlowdowns());
        assertEquals(0, result.getPhaseSwitchCount());
    }


    /**
     * Accepts a report containing only emergency vehicles.
     */
    @Test
    public void testAllVehiclesEmergency()
    {
        ReportInput input = empty();

        input.arrived = 2;
        input.completed = 2;
        input.emergencyArrived = 2;
        input.emergencyCompleted = 2;
        input.averageWait = 4.0;
        input.emergencyAverageWait = 4.0;

        SimulationResults result = input.build();

        assertEquals(2, result.getTotalEmergencyCompleted());
        assertEquals(0, result.getEmergencyUnfinishedCount());
    }


    /**
     * Accepts emergency arrivals without emergency completions.
     */
    @Test
    public void testUnfinishedEmergencyVehicles()
    {
        ReportInput input = populated();

        input.emergencyCompleted = 0;
        input.emergencyAverageWait = null;

        SimulationResults result = input.build();

        assertEquals(6, result.getEmergencyUnfinishedCount());
        assertNull(result.getAverageEmergencyWaitingTimeSeconds());
    }


    /**
     * Tests inclusive simulation duration boundaries.
     */
    @Test
    public void testDurationBoundariesAccepted()
    {
        ReportInput input = populated();

        input.duration = SimulationConfig.MIN_DURATION_SECONDS;
        assertEquals(60, input.build().getDurationSeconds());

        input.duration = SimulationConfig.MAX_DURATION_SECONDS;
        assertEquals(7200, input.build().getDurationSeconds());
    }


    /**
     * Rejects simulation durations outside permitted bounds.
     */
    @Test
    public void testInvalidDurations()
    {
        ReportInput input = populated();

        input.duration = 59;
        assertInvalidBuild(input);

        input.duration = 7201;
        assertInvalidBuild(input);

        input.duration = -1;
        assertInvalidBuild(input);
    }


    /**
     * Rejects negative arrival, completion, and crossing counts.
     */
    @Test
    public void testNegativeVehicleCounts()
    {
        ReportInput input = populated();
        input.arrived = -1;
        assertInvalidBuild(input);

        input = populated();
        input.completed = -1;
        assertInvalidBuild(input);

        input = populated();
        input.crossing = -1;
        assertInvalidBuild(input);
    }


    /**
     * Rejects inconsistent vehicle conservation in either direction.
     */
    @Test
    public void testVehicleConservationBothDirections()
    {
        ReportInput input = populated();

        input.arrived = 19;
        assertInvalidBuild(input);

        input.arrived = 21;
        assertInvalidBuild(input);

        input.arrived = 20;
        input.crossing = 3;
        assertInvalidBuild(input);
    }


    /**
     * Verifies conservation validation is safe against integer overflow.
     */
    @Test
    public void testVehicleConservationOverflowSafe()
    {
        ReportInput input = empty();

        input.finalQueues = ints(Integer.MAX_VALUE, Integer.MAX_VALUE, 0, 0);

        input.maximumQueues = ints(Integer.MAX_VALUE, Integer.MAX_VALUE, 0, 0);

        assertInvalidBuild(input);
    }


    /**
     * Rejects missing overall averages when vehicles have completed.
     */
    @Test
    public void testMissingOverallAverageRejected()
    {
        ReportInput input = populated();

        input.averageWait = null;

        assertInvalidBuild(input);
    }


    /**
     * Rejects defined overall averages without completed vehicles.
     */
    @Test
    public void testUnexpectedOverallAverageRejected()
    {
        ReportInput input = empty();

        input.averageWait = 0.0;

        assertInvalidBuild(input);
    }


    /**
     * Rejects negative and nonfinite overall averages.
     */
    @Test
    public void testInvalidOverallAverages()
    {
        ReportInput input = populated();

        input.averageWait = -1.0;
        assertInvalidBuild(input);

        input.averageWait = Double.NaN;
        assertInvalidBuild(input);

        input.averageWait = Double.POSITIVE_INFINITY;
        assertInvalidBuild(input);

        input.averageWait = Double.NEGATIVE_INFINITY;
        assertInvalidBuild(input);
    }


    /**
     * Rejects negative emergency arrival and completion counts.
     */
    @Test
    public void testNegativeEmergencyCounts()
    {
        ReportInput input = populated();

        input.emergencyArrived = -1;
        assertInvalidBuild(input);

        input.emergencyArrived = 6;
        input.emergencyCompleted = -1;
        assertInvalidBuild(input);
    }


    /**
     * Rejects emergency arrivals exceeding total arrivals.
     */
    @Test
    public void testEmergencyArrivalsCannotExceedTotalArrivals()
    {
        ReportInput input = populated();

        input.emergencyArrived = 21;

        assertInvalidBuild(input);
    }


    /**
     * Rejects emergency completions exceeding emergency arrivals.
     */
    @Test
    public void testEmergencyCompletionsCannotExceedEmergencyArrivals()
    {
        ReportInput input = populated();

        input.emergencyCompleted = 7;

        assertInvalidBuild(input);
    }


    /**
     * Rejects emergency completions exceeding total completions.
     */
    @Test
    public void testEmergencyCompletionsCannotExceedTotalCompletions()
    {
        ReportInput input = populated();

        input.emergencyCompleted = 6;
        input.completed = 5;
        input.finalQueues = ints(6, 4, 2, 1);
        input.maximumQueues = ints(6, 4, 2, 2);

        assertInvalidBuild(input);
    }


    /**
     * Rejects normal completions exceeding normal arrivals.
     */
    @Test
    public void testNormalCompletionsCannotExceedNormalArrivals()
    {
        ReportInput input = populated();

        input.emergencyArrived = 15;
        input.emergencyCompleted = 4;

        // Normal arrivals = 5; normal completions = 7.
        assertInvalidBuild(input);
    }


    /**
     * Rejects missing emergency averages when emergencies completed.
     */
    @Test
    public void testMissingEmergencyAverageRejected()
    {
        ReportInput input = populated();

        input.emergencyAverageWait = null;

        assertInvalidBuild(input);
    }


    /**
     * Rejects defined emergency averages without emergency completions.
     */
    @Test
    public void testUnexpectedEmergencyAverageRejected()
    {
        ReportInput input = populated();

        input.emergencyCompleted = 0;
        input.emergencyAverageWait = 0.0;

        assertInvalidBuild(input);
    }


    /**
     * Rejects negative and nonfinite emergency waiting-time averages.
     */
    @Test
    public void testInvalidEmergencyAverages()
    {
        ReportInput input = populated();

        input.emergencyAverageWait = -0.1;
        assertInvalidBuild(input);

        input.emergencyAverageWait = Double.NaN;
        assertInvalidBuild(input);

        input.emergencyAverageWait = Double.POSITIVE_INFINITY;
        assertInvalidBuild(input);

        input.emergencyAverageWait = Double.NEGATIVE_INFINITY;
        assertInvalidBuild(input);
    }


    /**
     * Accepts zero waiting-time averages for completed vehicles.
     */
    @Test
    public void testZeroWaitingAveragesAccepted()
    {
        ReportInput input = populated();

        input.averageWait = 0.0;
        input.emergencyAverageWait = 0.0;

        assertEquals(0.0, input.build().getAverageWaitingTimeSeconds(), 0.0);

        assertEquals(
            0.0,
            input.build().getAverageEmergencyWaitingTimeSeconds(),
            0.0);
    }


    /**
     * Rejects negative accident and slowdown counts.
     */
    @Test
    public void testNegativeIncidentCounts()
    {
        ReportInput input = populated();

        input.accidents = -1;
        assertInvalidBuild(input);

        input.accidents = 2;
        input.slowdowns = -1;
        assertInvalidBuild(input);
    }


    /**
     * Rejects invalid phase-switch counts.
     */
    @Test
    public void testInvalidPhaseSwitchCounts()
    {
        ReportInput input = populated();

        input.switches = -1;
        assertInvalidBuild(input);

        input.switches = 121;
        assertInvalidBuild(input);
    }


    /**
     * Tests the conservative bounds on phase-switch counts.
     */
    @Test
    public void testPhaseSwitchCountBoundaries()
    {
        ReportInput input = populated();

        input.switches = 0;
        assertEquals(0, input.build().getPhaseSwitchCount());

        input.switches = 120;
        assertEquals(120, input.build().getPhaseSwitchCount());
    }


    /**
     * Rejects null queue statistics maps.
     */
    @Test
    public void testNullQueueMaps()
    {
        ReportInput input = populated();
        input.finalQueues = null;
        assertInvalidBuild(input);

        input = populated();
        input.averageQueues = null;
        assertInvalidBuild(input);

        input = populated();
        input.maximumQueues = null;
        assertInvalidBuild(input);
    }


    /**
     * Rejects queue maps missing required directions.
     */
    @Test
    public void testMissingQueueMapDirections()
    {
        ReportInput input = populated();
        input.finalQueues.remove(Direction.WEST);
        assertInvalidBuild(input);

        input = populated();
        input.averageQueues.remove(Direction.WEST);
        assertInvalidBuild(input);

        input = populated();
        input.maximumQueues.remove(Direction.WEST);
        assertInvalidBuild(input);
    }


    /**
     * Rejects extra keys in queue maps.
     */
    @Test
    public void testExtraQueueMapKeys()
    {
        ReportInput input = populated();

        input.finalQueues = new HashMap<>(input.finalQueues);
        input.finalQueues.put(null, 0);
        assertInvalidBuild(input);

        input = populated();

        input.averageQueues = new HashMap<>(input.averageQueues);
        input.averageQueues.put(null, 0.0);
        assertInvalidBuild(input);

        input = populated();

        input.maximumQueues = new HashMap<>(input.maximumQueues);
        input.maximumQueues.put(null, 0);
        assertInvalidBuild(input);
    }


    /**
     * Rejects null queue statistic values.
     */
    @Test
    public void testNullQueueValues()
    {
        ReportInput input = populated();
        input.finalQueues.put(Direction.NORTH, null);
        assertInvalidBuild(input);

        input = populated();
        input.averageQueues.put(Direction.NORTH, null);
        assertInvalidBuild(input);

        input = populated();
        input.maximumQueues.put(Direction.NORTH, null);
        assertInvalidBuild(input);
    }


    /**
     * Rejects negative queue statistics.
     */
    @Test
    public void testNegativeQueueStatistics()
    {
        ReportInput input = populated();
        input.finalQueues.put(Direction.NORTH, -1);
        assertInvalidBuild(input);

        input = populated();
        input.averageQueues.put(Direction.NORTH, -0.1);
        assertInvalidBuild(input);

        input = populated();
        input.maximumQueues.put(Direction.NORTH, -1);
        assertInvalidBuild(input);
    }


    /**
     * Rejects NaN and infinite average queue lengths.
     */
    @Test
    public void testNonfiniteQueueAverages()
    {
        ReportInput input = populated();

        input.averageQueues.put(Direction.EAST, Double.NaN);
        assertInvalidBuild(input);

        input.averageQueues.put(Direction.EAST, Double.POSITIVE_INFINITY);
        assertInvalidBuild(input);

        input.averageQueues.put(Direction.EAST, Double.NEGATIVE_INFINITY);
        assertInvalidBuild(input);
    }


    /**
     * Rejects final queues larger than their maximum values.
     */
    @Test
    public void testFinalQueueCannotExceedMaximum()
    {
        ReportInput input = populated();

        input.maximumQueues.put(Direction.NORTH, 2);

        assertInvalidBuild(input);
    }


    /**
     * Rejects average queues larger than their maximum values.
     */
    @Test
    public void testAverageQueueCannotExceedMaximum()
    {
        ReportInput input = populated();

        input.averageQueues.put(Direction.NORTH, 4.1);

        assertInvalidBuild(input);
    }


    /**
     * Accepts average queue lengths equal to maximum lengths.
     */
    @Test
    public void testQueueAverageEqualToMaximumAllowed()
    {
        ReportInput input = populated();

        input.averageQueues.put(Direction.NORTH, 4.0);

        assertEquals(
            4.0,
            input.build().getAverageQueueLength(Direction.NORTH),
            0.0);
    }


    /**
     * Verifies defensive copying of input maps.
     */
    @Test
    public void testInputMapsDefensivelyCopied()
    {
        ReportInput input = populated();
        SimulationResults result = input.build();

        input.finalQueues.put(Direction.NORTH, 999);
        input.averageQueues.put(Direction.NORTH, 99.0);
        input.maximumQueues.put(Direction.NORTH, 999);

        assertEquals(3, result.getFinalQueueLength(Direction.NORTH));

        assertEquals(1.5, result.getAverageQueueLength(Direction.NORTH), 0.0);

        assertEquals(4, result.getMaximumQueueLength(Direction.NORTH));
    }


    /**
     * Verifies all returned queue maps are unmodifiable.
     */
    @Test
    public void testReturnedMapsUnmodifiable()
    {
        SimulationResults result = populated().build();

        try
        {
            result.getFinalQueueLengths().clear();
            fail("Expected unmodifiable final queue map.");
        }
        catch (UnsupportedOperationException expected)
        {
            // Expected.
        }

        try
        {
            result.getAverageQueueLengths().put(Direction.NORTH, 9.0);
            fail("Expected unmodifiable average queue map.");
        }
        catch (UnsupportedOperationException expected)
        {
            // Expected.
        }

        try
        {
            result.getMaximumQueueLengths().remove(Direction.WEST);
            fail("Expected unmodifiable maximum queue map.");
        }
        catch (UnsupportedOperationException expected)
        {
            // Expected.
        }

        assertEquals(3, result.getFinalQueueLength(Direction.NORTH));
    }


    /**
     * Rejects null direction arguments in queue queries.
     */
    @Test
    public void testNullDirectionQueries()
    {
        SimulationResults result = populated().build();

        assertInvalid(() -> result.getFinalQueueLength(null));
        assertInvalid(() -> result.getAverageQueueLength(null));
        assertInvalid(() -> result.getMaximumQueueLength(null));
    }


    /**
     * Verifies independently constructed reports retain their statistics.
     */
    @Test
    public void testIndependentResults()
    {
        SimulationResults populatedResult = populated().build();
        SimulationResults emptyResult = empty().build();

        assertEquals(6, populatedResult.getTotalEmergencyArrived());
        assertEquals(0, emptyResult.getTotalEmergencyArrived());

        assertEquals(2, populatedResult.getTotalAccidents());
        assertEquals(0, emptyResult.getTotalAccidents());

        assertEquals(3, populatedResult.getFinalQueueLength(Direction.NORTH));

        assertEquals(0, emptyResult.getFinalQueueLength(Direction.NORTH));
    }

    // ------------------------------------------------------------
    // Fixed/adaptive signal strategy tests
    // ------------------------------------------------------------


    /**
     * Verifies a fixed-mode report retains its strategy and statistics.
     */
    @Test
    public void testFixedModeResults()
    {
        ReportInput input = populated();

        input.mode = SignalMode.FIXED;

        SimulationResults result = input.build();

        assertEquals(SignalMode.FIXED, result.getSignalMode());
        assertEquals(120, result.getDurationSeconds());

        assertEquals(20, result.getTotalArrived());
        assertEquals(11, result.getTotalCompleted());
        assertEquals(7, result.getWaitingCount());
        assertEquals(2, result.getCrossingCount());

        assertEquals(6.5, result.getAverageWaitingTimeSeconds(), 0.0);

        assertEquals(6, result.getTotalEmergencyArrived());
        assertEquals(4, result.getTotalEmergencyCompleted());

        assertEquals(2, result.getTotalAccidents());
        assertEquals(3, result.getTotalSlowdowns());
        assertEquals(5, result.getPhaseSwitchCount());
    }


    /**
     * Verifies both strategies are accepted without vehicle arrivals.
     */
    @Test
    public void testBothModesWithoutTraffic()
    {
        for (SignalMode mode : SignalMode.values())
        {
            ReportInput input = empty();
            input.mode = mode;

            SimulationResults result = input.build();

            assertEquals(mode, result.getSignalMode());
            assertEquals(0, result.getTotalArrived());
            assertNull(result.getAverageWaitingTimeSeconds());
        }
    }


    /**
     * Rejects a null signal mode in an otherwise valid report.
     */
    @Test
    public void testNullSignalModeRejected()
    {
        ReportInput input = populated();

        input.mode = null;

        assertInvalidBuild(input);
    }


    /**
     * Verifies existing results retain their strategy when the fixture is
     * reused to construct a different report.
     */
    @Test
    public void testModeRemainsImmutableAcrossReports()
    {
        ReportInput input = populated();

        input.mode = SignalMode.FIXED;
        SimulationResults fixed = input.build();

        input.mode = SignalMode.ADAPTIVE;
        SimulationResults adaptive = input.build();

        assertEquals(SignalMode.FIXED, fixed.getSignalMode());
        assertEquals(SignalMode.ADAPTIVE, adaptive.getSignalMode());
    }


    /**
     * Verifies the original V2 constructor defaults to adaptive mode.
     */
    @Test
    public void testOriginalConstructorDefaultsToAdaptive()
    {
        ReportInput input = populated();

        SimulationResults result = new SimulationResults(
            input.duration,
            input.arrived,
            input.completed,
            input.crossing,
            input.averageWait,
            input.finalQueues,
            input.averageQueues,
            input.maximumQueues,
            input.emergencyArrived,
            input.emergencyCompleted,
            input.emergencyAverageWait,
            input.accidents,
            input.slowdowns,
            input.switches);

        assertEquals(SignalMode.ADAPTIVE, result.getSignalMode());

        assertEquals(input.completed, result.getTotalCompleted());

        assertEquals(input.switches, result.getPhaseSwitchCount());
    }


    /**
     * Verifies fixed-mode reports still enforce existing validation.
     */
    @Test
    public void testFixedModeStillValidatesMetrics()
    {
        ReportInput input = populated();

        input.mode = SignalMode.FIXED;

        input.arrived = 19;
        assertInvalidBuild(input);

        input.arrived = 20;
        input.averageWait = null;
        assertInvalidBuild(input);
    }
}
