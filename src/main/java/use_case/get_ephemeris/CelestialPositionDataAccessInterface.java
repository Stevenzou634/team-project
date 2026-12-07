package use_case.get_ephemeris;

import entity.EphemerisData;
import entity.ObserverLocation;

import java.time.Instant;
import java.util.List;


public interface CelestialPositionDataAccessInterface {

    /**
     * Returns the ephemeris.
     * @param objectName the object name
     * @param location the location
     * @param startTime the start time
     * @param endTime the end time
     * @return the ephemeris
     */
    List<EphemerisData> getEphemeris(
            String objectName,
            ObserverLocation location,
            Instant startTime,
            Instant endTime
    );
}
