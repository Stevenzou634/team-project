package use_case.get_ephemeris;

import entity.ObserverLocation;
import java.time.Instant;

/**
 * The Input Data for the Best Viewing Times Use Case.
 */
public class GetEphemerisInputData {

    /** The object name. */
    private final String objectName;
    /** The location. */
    private final ObserverLocation location;
    /** The start time. */
    private final Instant startTime;
    /** The end time. */
    private final Instant endTime;

    /**
     * Creates a get ephemeris input data instance.
     * @param providedObjectName the object name
     * @param longitude the longitude
     * @param latitude the latitude
     * @param providedStartTime the start time
     * @param providedEndTime the end time
     */
    public GetEphemerisInputData(final String providedObjectName,
            final double longitude, final double latitude,
            final Instant providedStartTime,
                                 final Instant providedEndTime) {
        this.objectName = providedObjectName;
        this.location = new ObserverLocation(latitude, longitude);
        this.startTime = providedStartTime;
        this.endTime = providedEndTime;
    }

    /**
     * Returns the object name.
     * @return the object name
     */
    public String getObjectName() {
        return objectName;
    }
    /**
     * Returns the location.
     * @return the location
     */
    public ObserverLocation getLocation() {
        return location;
    }
    /**
     * Returns the start time.
     * @return the start time
     */
    public Instant getStartTime() {
        return startTime;
    }
    /**
     * Returns the end time.
     * @return the end time
     */
    public Instant getEndTime() {
        return endTime;
    }
}
