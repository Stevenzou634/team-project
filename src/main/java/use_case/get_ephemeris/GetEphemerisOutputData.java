package use_case.get_ephemeris;

import entity.EphemerisData;

import java.util.ArrayList;
import java.util.List;

/**
 * Output Data for the Get Ephemeris Data Use Case.
 */
public class GetEphemerisOutputData {

    /** The ephemeris data. */
    private final List<EphemerisData> ephemerisData;

    /**
     * Creates a get ephemeris output data instance.
     * @param providedEphemerisData the ephemeris data
     */
    public GetEphemerisOutputData(final List<EphemerisData>
            providedEphemerisData) {
        this.ephemerisData = new ArrayList<>(providedEphemerisData);
    }

    /**
     * Returns the ephemeris data.
     * @return the ephemeris data
     */
    public List<EphemerisData> getEphemerisData() {
        return new ArrayList<>(ephemerisData);
    }
}
