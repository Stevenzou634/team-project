package interface_adapter.get_ephemeris;

import use_case.get_ephemeris.GetEphemerisOutputBoundary;
import use_case.get_ephemeris.GetEphemerisOutputData;

/**
 * The Presenter for the Get Ephemeris Use Case.
 */
public class GetEphemerisPresenter implements GetEphemerisOutputBoundary {

    /** The ephemeris view model. */
    private final GetEphemerisViewModel ephemerisViewModel;

    /**
     * Creates a get ephemeris presenter instance.
     * @param providedEphemerisViewModel the ephemeris view model
     */
    public GetEphemerisPresenter(final GetEphemerisViewModel
            providedEphemerisViewModel) {
        this.ephemerisViewModel = providedEphemerisViewModel;
    }

    /**
     * Prepare success view.
     * @param response the response
     */
    @Override
    public void prepareSuccessView(final GetEphemerisOutputData response) {
        final GetEphemerisState state = ephemerisViewModel.getState();

        state.setEphemerisData(response.getEphemerisData());
        state.setEphemerisError(null);

        ephemerisViewModel.notifyStateChanged();
    }

    /**
     * Prepare fail view.
     * @param error the error
     */
    @Override
    public void prepareFailView(final String error) {
        final GetEphemerisState state = ephemerisViewModel.getState();

        state.setEphemerisError(error);
        state.setEphemerisData(java.util.List.of());

        ephemerisViewModel.notifyStateChanged();
    }
}
