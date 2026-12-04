package defaultPackage;

/**
 * Defines the available traffic signal control strategies.
 */
public enum SignalMode
{
    /**
     * Signals switch according to predefined green durations, regardless of
     * traffic demand or emergency requests.
     */
    FIXED,

    /**
     * Signals adjust their green durations based on queue lengths, emergency
     * requests, and minimum and maximum green times.
     */
    ADAPTIVE
}
