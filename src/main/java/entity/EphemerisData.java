package entity;

import java.util.List;

/**
 * A set of ephemeris data for a single object at a single point in time.
 */
public class EphemerisData {
    /** The name. */
    private final String name;
    /** The time. */
    private final int time;
    /** The longitude. */
    private final float longitude;
    /** The latitude. */
    private final float latitude;
    /** The azimuth. */
    private final float azimuth;
    /** The altitude. */
    private final float altitude;

    /**
     * Creates an EphemerisData with given name, time, longitude, latitude,
     * azimuth, and altitude.
     * @param providedName The name of the observed object.
     * @param providedTime The time of the observation as a UNIX timestamp.
     * @param providedLongitude The longitude of the observation point on Earth.
     * @param providedLatitude The latitude of the observation point on Earth.
     * @param providedAzimuth The azimuth of the observed object relative to the
     * observation point.
     * @param providedAltitude The altitude of the observed object relative to
     * the observation point.
     */
    public EphemerisData(final String providedName, final int providedTime,
            final float providedLongitude, final float providedLatitude,
            final float providedAzimuth, final float providedAltitude) {
        this.name = providedName;
        this.time = providedTime;
        this.longitude = providedLongitude;
        this.latitude = providedLatitude;
        this.azimuth = providedAzimuth;
        this.altitude = providedAltitude;
    }

    /**
     * Gets the name of the observed object.
     * @return The name of the observed object.
     */
    public String getName() {
        return this.name;
    }
    /**
     * Gets the time of the observation in UNIX timestamp format.
     * @return The time of the observation in UNIX timestamp format.
     */
    public int getTime() {
        return this.time;
    }
    /**
     * Gets the observation location's coordinates.
     * @return The coordinates of the observation location as a longitude,
     * latitude pair.
     */
    public List<Float> getObservationLocation() {
        return List.of(this.longitude, this.latitude);
    }
    /**
     * Gets the relative location of the observed object.
     * @return The relative location of the observed object as a pair of
     * relative azimuth and altitude angles.
     */
    public List<Float> getObservedObjectLocation() {
        return List.of(this.azimuth, this.altitude);
    }
}
