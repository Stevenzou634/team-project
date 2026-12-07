package entity;

/**
 * A place on Earth where the user observes from.
 * Latitude: north is positive. Longitude: east is positive.
 */
public class ObserverLocation {
    /** The max latitude. */
    private static final double MAX_LATITUDE = 90.0;
    /** The max longitude. */
    private static final double MAX_LONGITUDE = 180.0;

    /** The latitude. */
    private final double latitude;
    /** The longitude. */
    private final double longitude;

    /**
     * Creates an observer location instance.
     * @param providedLatitude the latitude
     * @param providedLongitude the longitude
     */
    public ObserverLocation(final double providedLatitude,
            final double providedLongitude) {
        this.latitude = providedLatitude;
        this.longitude = providedLongitude;
    }

    /**
     * Returns the latitude.
     * @return the latitude
     */
    public double getLatitude() {
        return latitude;
    }
    /**
     * Returns the longitude.
     * @return the longitude
     */
    public double getLongitude() {
        return longitude;
    }
    /**
     * Returns true if latitude is in [-90, 90] and longitude is in [-180, 180].
     * @return whether the condition is satisfied
     */
    public boolean isValid() {
        return Math.abs(latitude) <= MAX_LATITUDE && Math.abs(
                longitude) <= MAX_LONGITUDE;
    }
}
