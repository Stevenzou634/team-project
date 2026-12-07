package use_case.saved_queries;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Contains the saved observations and the index of the selected observation.
 */
public class SavedQueriesOutputData {
    /** The results. */
    private final List<ObservationData> results;
    /** The selected index. */
    private final int selectedIndex;

    /**
     * Creates a SavedQueriesOutputData with the given results and index.
     * @param providedResults The list of saved observations.
     * @param providedSelectedIndex The selected index, or -1 if nothing is
     * selected.
     */
    public SavedQueriesOutputData(final List<ObservationData> providedResults,
                                  final int providedSelectedIndex) {
        this.results = Collections.unmodifiableList(
                new ArrayList<>(providedResults));
        this.selectedIndex = providedSelectedIndex;
    }

    /**
     * Gets the saved observations.
     * @return An unmodifiable list of saved observations.
     */
    public List<ObservationData> getResults() {
        return results;
    }
    /**
     * Gets the index of the selected observation.
     * @return The selected index, or -1 if nothing is selected.
     */
    public int getSelectedIndex() {
        return selectedIndex;
    }
    /**
     * Contains the values of one observation needed by the presenter.
     */
    public static class ObservationData {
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
         * Creates an ObservationData with the given observation values.
         * @param providedName The name of the observed object.
         * @param providedTime The observation time as a UNIX timestamp.
         * @param providedLongitude The longitude of the observation point.
         * @param providedLatitude The latitude of the observation point.
         * @param providedAzimuth The azimuth of the observed object.
         * @param providedAltitude The altitude of the observed object.
         */
        public ObservationData(final String providedName,
                final int providedTime, final float providedLongitude,
                               final float providedLatitude,
                                       final float providedAzimuth,
                                       final float providedAltitude) {
            this.name = providedName;
            this.time = providedTime;
            this.longitude = providedLongitude;
            this.latitude = providedLatitude;
            this.azimuth = providedAzimuth;
            this.altitude = providedAltitude;
        }

        /** @return The name of the observed object. */
        public String getName() {
            return name;
        }
        /** @return The observation time as a UNIX timestamp. */
        public int getTime() {
            return time;
        }
        /** @return The longitude of the observation point. */
        public float getLongitude() {
            return longitude;
        }
        /** @return The latitude of the observation point. */
        public float getLatitude() {
            return latitude;
        }
        /** @return The azimuth of the observed object. */
        public float getAzimuth() {
            return azimuth;
        }
        /** @return The altitude of the observed object. */
        public float getAltitude() {
            return altitude;
        }
    }
}
