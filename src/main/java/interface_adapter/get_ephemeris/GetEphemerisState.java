package interface_adapter.get_ephemeris;

import entity.EphemerisData;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Get Ephemeris View Model.
 */
public class GetEphemerisState {

    /** The ephemeris data. */
    private List<EphemerisData> ephemerisData = new ArrayList<>();
    /** The ephemeris error. */
    private String ephemerisError;

    /**
     * Returns the ephemeris data.
     * @return the ephemeris data
     */
    public List<EphemerisData> getEphemerisData() {
        return new ArrayList<>(ephemerisData);
    }
    /**
     * Updates the ephemeris data.
     * @param providedEphemerisData the ephemeris data
     */
    public void setEphemerisData(final List<EphemerisData>
            providedEphemerisData) {
        this.ephemerisData = new ArrayList<>(providedEphemerisData);
    }

    /**
     * Returns the ephemeris error.
     * @return the ephemeris error
     */
    public String getEphemerisError() {
        return ephemerisError;
    }
    /**
     * Updates the ephemeris error.
     * @param providedEphemerisError the ephemeris error
     */
    public void setEphemerisError(final String providedEphemerisError) {
        this.ephemerisError = providedEphemerisError;
    }
}
