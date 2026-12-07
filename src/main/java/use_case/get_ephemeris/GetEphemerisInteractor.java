package use_case.get_ephemeris;

import entity.EphemerisData;

import java.util.List;

/**
 * Interactor for the Get Ephemeris Use Case.
 */
public class GetEphemerisInteractor implements GetEphemerisInputBoundary {

    /** The data access. */
    private final CelestialPositionDataAccessInterface dataAccess;
    /** The output boundary. */
    private final GetEphemerisOutputBoundary outputBoundary;

    /**
     * Creates a get ephemeris interactor instance.
     * @param providedDataAccess the data access
     * @param providedOutputBoundary the output boundary
     */
    public GetEphemerisInteractor(final CelestialPositionDataAccessInterface
            providedDataAccess,
                                  final GetEphemerisOutputBoundary
                                          providedOutputBoundary) {
        this.dataAccess = providedDataAccess;
        this.outputBoundary = providedOutputBoundary;
    }

    /**
     * Execute.
     * @param inputData the input data
     */
    @Override
    public void execute(final GetEphemerisInputData inputData) {
        if (inputData == null) {
            outputBoundary.prepareFailView("Invalid input data.");
            return;
        }

        if (inputData.getObjectName() == null
                || inputData.getObjectName().isBlank()) {
            outputBoundary.prepareFailView("Invalid celestial object.");
            return;
        }

        if (inputData.getLocation() == null
                || !inputData.getLocation().isValid()) {
            outputBoundary.prepareFailView("Invalid observer location.");
            return;
        }

        if (inputData.getStartTime() == null
                || inputData.getEndTime() == null
                || !inputData.getStartTime().isBefore(inputData.getEndTime())) {
            outputBoundary.prepareFailView("Invalid time range.");
            return;
        }

        List<EphemerisData> ephemerisData;
        try {
            ephemerisData = dataAccess.getEphemeris(
                inputData.getObjectName(),
                inputData.getLocation(),
                inputData.getStartTime(),
                inputData.getEndTime()
            );
        } catch (RuntimeException exception) {
            outputBoundary.prepareFailView(
                    "Unable to retrieve ephemeris data.");
            return;
        }

        if (ephemerisData == null || ephemerisData.isEmpty()) {
            outputBoundary.prepareFailView("No ephemeris data found.");
            return;
        }

        outputBoundary.prepareSuccessView(
                new GetEphemerisOutputData(ephemerisData)
        );
    }
}
