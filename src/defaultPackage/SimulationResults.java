package defaultPackage;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Immutable final report for a completed intersection simulation. Includes
 * signal strategy, overall and emergency vehicle statistics, incident counts,
 * signal switching, and queue measurements.
 */
public final class SimulationResults
{
    private final SignalMode signalMode;
    private final int durationSeconds;
    private final int totalArrived;
    private final int totalCompleted;
    private final int waitingCount;
    private final int crossingCount;
    private final int totalEmergencyArrived;
    private final int totalEmergencyCompleted;
    private final int totalAccidents;
    private final int totalSlowdowns;
    private final int phaseSwitchCount;

    private final Double averageWaitingTimeSeconds;
    private final Double averageEmergencyWaitingTimeSeconds;

    private final Map<Direction, Integer> finalQueueLengths;
    private final Map<Direction, Double> averageQueueLengths;
    private final Map<Direction, Integer> maximumQueueLengths;

    /**
     * Constructs an adaptive-mode report using the original V2 signature.
     * Retained for existing callers and test fixtures. New model code must use
     * the overload that explicitly supplies the run's signal mode.
     *
     * @param durationSeconds
     *            total simulation duration
     * @param totalArrived
     *            all generated vehicles
     * @param totalCompleted
     *            all completed crossings
     * @param crossingCount
     *            vehicles still crossing
     * @param averageWaitingTimeSeconds
     *            mean completed vehicle wait
     * @param finalQueueLengths
     *            final queue lengths
     * @param averageQueueLengths
     *            average queue lengths
     * @param maximumQueueLengths
     *            maximum queue lengths
     * @param totalEmergencyArrived
     *            generated emergency vehicles
     * @param totalEmergencyCompleted
     *            completed emergency vehicles
     * @param averageEmergencyWaitingTimeSeconds
     *            mean emergency wait
     * @param totalAccidents
     *            accidents started
     * @param totalSlowdowns
     *            slowdowns started
     * @param phaseSwitchCount
     *            signal phase changes
     * @throws IllegalArgumentException
     *             if supplied data is inconsistent
     */
    public SimulationResults(
        int durationSeconds,
        int totalArrived,
        int totalCompleted,
        int crossingCount,
        Double averageWaitingTimeSeconds,
        Map<Direction, Integer> finalQueueLengths,
        Map<Direction, Double> averageQueueLengths,
        Map<Direction, Integer> maximumQueueLengths,
        int totalEmergencyArrived,
        int totalEmergencyCompleted,
        Double averageEmergencyWaitingTimeSeconds,
        int totalAccidents,
        int totalSlowdowns,
        int phaseSwitchCount)
    {
        this(
            durationSeconds,
            totalArrived,
            totalCompleted,
            crossingCount,
            averageWaitingTimeSeconds,
            finalQueueLengths,
            averageQueueLengths,
            maximumQueueLengths,
            totalEmergencyArrived,
            totalEmergencyCompleted,
            averageEmergencyWaitingTimeSeconds,
            totalAccidents,
            totalSlowdowns,
            phaseSwitchCount,
            SignalMode.ADAPTIVE);
    }


    /**
     * Constructs a validated immutable report for a completed simulation.
     * Waiting-time averages include only vehicles that have completed. Each
     * incident is counted once at its start.
     *
     * @param durationSeconds
     *            total simulation duration
     * @param totalArrived
     *            all generated vehicles
     * @param totalCompleted
     *            all completed crossings
     * @param crossingCount
     *            vehicles still crossing
     * @param averageWaitingTimeSeconds
     *            mean completed vehicle wait
     * @param finalQueueLengths
     *            final queue lengths
     * @param averageQueueLengths
     *            average queue lengths
     * @param maximumQueueLengths
     *            maximum queue lengths
     * @param totalEmergencyArrived
     *            generated emergency vehicles
     * @param totalEmergencyCompleted
     *            completed emergency vehicles
     * @param averageEmergencyWaitingTimeSeconds
     *            mean emergency wait
     * @param totalAccidents
     *            accidents started
     * @param totalSlowdowns
     *            slowdowns started
     * @param phaseSwitchCount
     *            signal phase changes
     * @param signalMode
     *            signal strategy used for this run
     * @throws IllegalArgumentException
     *             if supplied data is inconsistent
     */
    public SimulationResults(
        int durationSeconds,
        int totalArrived,
        int totalCompleted,
        int crossingCount,
        Double averageWaitingTimeSeconds,
        Map<Direction, Integer> finalQueueLengths,
        Map<Direction, Double> averageQueueLengths,
        Map<Direction, Integer> maximumQueueLengths,
        int totalEmergencyArrived,
        int totalEmergencyCompleted,
        Double averageEmergencyWaitingTimeSeconds,
        int totalAccidents,
        int totalSlowdowns,
        int phaseSwitchCount,
        SignalMode signalMode)
    {
        if (signalMode == null)
        {
            throw new IllegalArgumentException("Signal mode cannot be null.");
        }

        if (durationSeconds < SimulationConfig.MIN_DURATION_SECONDS
            || durationSeconds > SimulationConfig.MAX_DURATION_SECONDS)
        {
            throw new IllegalArgumentException("Invalid simulation duration.");
        }

        if (totalArrived < 0 || totalCompleted < 0 || crossingCount < 0)
        {
            throw new IllegalArgumentException(
                "Vehicle counts cannot be negative.");
        }

        if (totalEmergencyArrived < 0 || totalEmergencyArrived > totalArrived
            || totalEmergencyCompleted < 0
            || totalEmergencyCompleted > totalEmergencyArrived
            || totalEmergencyCompleted > totalCompleted
            || totalCompleted - totalEmergencyCompleted > totalArrived
                - totalEmergencyArrived)
        {
            throw new IllegalArgumentException(
                "Emergency and normal completion counts must be "
                    + "subsets of arrivals.");
        }

        if (totalAccidents < 0 || totalSlowdowns < 0 || phaseSwitchCount < 0
            || phaseSwitchCount > durationSeconds)
        {
            throw new IllegalArgumentException(
                "Incident and phase-switch counts must be valid.");
        }

        requireAverage(
            "Overall waiting time",
            averageWaitingTimeSeconds,
            totalCompleted);

        requireAverage(
            "Emergency waiting time",
            averageEmergencyWaitingTimeSeconds,
            totalEmergencyCompleted);

        if (finalQueueLengths == null || averageQueueLengths == null
            || maximumQueueLengths == null
            || finalQueueLengths.size() != Direction.values().length
            || averageQueueLengths.size() != Direction.values().length
            || maximumQueueLengths.size() != Direction.values().length)
        {
            throw new IllegalArgumentException(
                "Each queue map must contain exactly four directions.");
        }

        EnumMap<Direction, Integer> finalCopy = new EnumMap<>(Direction.class);

        EnumMap<Direction, Double> averageCopy = new EnumMap<>(Direction.class);

        EnumMap<Direction, Integer> maximumCopy =
            new EnumMap<>(Direction.class);

        long totalWaiting = 0L;

        for (Direction direction : Direction.values())
        {
            Integer finalLength = finalQueueLengths.get(direction);
            Double averageLength = averageQueueLengths.get(direction);
            Integer maximumLength = maximumQueueLengths.get(direction);

            if (finalLength == null || finalLength < 0 || averageLength == null
                || !Double.isFinite(averageLength) || averageLength < 0.0
                || maximumLength == null || maximumLength < 0
                || maximumLength < finalLength || averageLength > maximumLength)
            {
                throw new IllegalArgumentException(
                    "Invalid queue statistics for " + direction + ".");
            }

            finalCopy.put(direction, finalLength);
            averageCopy.put(direction, averageLength);
            maximumCopy.put(direction, maximumLength);

            totalWaiting += finalLength;
        }

        // Long arithmetic prevents overflow during conservation checks.
        if (totalWaiting + (long)crossingCount + totalCompleted != totalArrived)
        {
            throw new IllegalArgumentException(
                "Arrived must equal waiting + crossing + completed.");
        }

        this.signalMode = signalMode;
        this.durationSeconds = durationSeconds;
        this.totalArrived = totalArrived;
        this.totalCompleted = totalCompleted;
        this.waitingCount = (int)totalWaiting;
        this.crossingCount = crossingCount;
        this.totalEmergencyArrived = totalEmergencyArrived;
        this.totalEmergencyCompleted = totalEmergencyCompleted;

        this.averageWaitingTimeSeconds = averageWaitingTimeSeconds;
        this.averageEmergencyWaitingTimeSeconds =
            averageEmergencyWaitingTimeSeconds;

        this.totalAccidents = totalAccidents;
        this.totalSlowdowns = totalSlowdowns;
        this.phaseSwitchCount = phaseSwitchCount;

        this.finalQueueLengths = Collections.unmodifiableMap(finalCopy);

        this.averageQueueLengths = Collections.unmodifiableMap(averageCopy);

        this.maximumQueueLengths = Collections.unmodifiableMap(maximumCopy);
    }


    /**
     * Validates an average against its completed vehicle count.
     *
     * @param label
     *            metric name
     * @param average
     *            nullable waiting-time average
     * @param completed
     *            completed vehicle count
     * @throws IllegalArgumentException
     *             if the average is inconsistent
     */
    private static
        void
        requireAverage(String label, Double average, int completed)
    {
        if ((completed == 0 && average != null) || (completed > 0
            && (average == null || !Double.isFinite(average) || average < 0.0)))
        {
            throw new IllegalArgumentException("Invalid " + label + ".");
        }
    }


    /**
     * @return signal strategy used to produce this report
     */
    public SignalMode getSignalMode()
    {
        return signalMode;
    }


    /**
     * @return total simulation duration in seconds
     */
    public int getDurationSeconds()
    {
        return durationSeconds;
    }


    /**
     * @return total arrivals, including emergency vehicles
     */
    public int getTotalArrived()
    {
        return totalArrived;
    }


    /**
     * @return total completions, including emergency vehicles
     */
    public int getTotalCompleted()
    {
        return totalCompleted;
    }


    /**
     * @return vehicles still waiting across all four approaches
     */
    public int getWaitingCount()
    {
        return waitingCount;
    }


    /**
     * @return vehicles still crossing at the end of the run
     */
    public int getCrossingCount()
    {
        return crossingCount;
    }


    /**
     * @return average completed vehicle wait, or null if none completed
     */
    public Double getAverageWaitingTimeSeconds()
    {
        return averageWaitingTimeSeconds;
    }


    /**
     * @return emergency vehicles generated, included in total arrivals
     */
    public int getTotalEmergencyArrived()
    {
        return totalEmergencyArrived;
    }


    /**
     * @return emergency vehicles completed, included in total completions
     */
    public int getTotalEmergencyCompleted()
    {
        return totalEmergencyCompleted;
    }


    /**
     * @return emergency vehicles not completed by simulation termination
     */
    public int getEmergencyUnfinishedCount()
    {
        return totalEmergencyArrived - totalEmergencyCompleted;
    }


    /**
     * @return average completed emergency wait, or null if none completed
     */
    public Double getAverageEmergencyWaitingTimeSeconds()
    {
        return averageEmergencyWaitingTimeSeconds;
    }


    /**
     * @return accidents that began during the run
     */
    public int getTotalAccidents()
    {
        return totalAccidents;
    }


    /**
     * @return slowdowns that began during the run
     */
    public int getTotalSlowdowns()
    {
        return totalSlowdowns;
    }


    /**
     * @return total signal phase changes during the run
     */
    public int getPhaseSwitchCount()
    {
        return phaseSwitchCount;
    }


    /**
     * @return immutable map of final queue lengths
     */
    public Map<Direction, Integer> getFinalQueueLengths()
    {
        return finalQueueLengths;
    }


    /**
     * @return immutable map of average queue lengths
     */
    public Map<Direction, Double> getAverageQueueLengths()
    {
        return averageQueueLengths;
    }


    /**
     * @return immutable map of maximum queue lengths
     */
    public Map<Direction, Integer> getMaximumQueueLengths()
    {
        return maximumQueueLengths;
    }


    /**
     * Returns the final queue length for an approach.
     *
     * @param direction
     *            incoming approach
     * @return final queue length
     * @throws IllegalArgumentException
     *             if direction is null
     */
    public int getFinalQueueLength(Direction direction)
    {
        requireDirection(direction);
        return finalQueueLengths.get(direction);
    }


    /**
     * Returns the average queue length for an approach.
     *
     * @param direction
     *            incoming approach
     * @return average queue length
     * @throws IllegalArgumentException
     *             if direction is null
     */
    public double getAverageQueueLength(Direction direction)
    {
        requireDirection(direction);
        return averageQueueLengths.get(direction);
    }


    /**
     * Returns the maximum sampled queue length for an approach.
     *
     * @param direction
     *            incoming approach
     * @return maximum queue length
     * @throws IllegalArgumentException
     *             if direction is null
     */
    public int getMaximumQueueLength(Direction direction)
    {
        requireDirection(direction);
        return maximumQueueLengths.get(direction);
    }


    /**
     * Validates a direction used for queue statistics queries.
     *
     * @param direction
     *            direction to validate
     * @throws IllegalArgumentException
     *             if direction is null
     */
    private static void requireDirection(Direction direction)
    {
        if (direction == null)
        {
            throw new IllegalArgumentException("Direction cannot be null.");
        }
    }
}
