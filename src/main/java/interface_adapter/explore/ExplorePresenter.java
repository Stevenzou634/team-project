package interface_adapter.explore;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.ViewManagerModel;
import use_case.explore.ExploreOutputBoundary;
import use_case.explore.ExploreOutputData;
import use_case.explore.PhotoOutputData;

/**
 * The Presenter for the Explore Use Case.
 */
public class ExplorePresenter implements ExploreOutputBoundary {

    /** The explore view model. */
    private final ExploreViewModel exploreViewModel;
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates an ExplorePresenter with given view models.
     * @param providedViewManagerModel The model of the view manager, used to
     * switch to the Explore View.
     * @param providedExploreViewModel The view model for the Explore View.
     */
    public ExplorePresenter(final ViewManagerModel providedViewManagerModel,
            final ExploreViewModel providedExploreViewModel) {
        this.viewManagerModel = providedViewManagerModel;
        this.exploreViewModel = providedExploreViewModel;
    }

    /**
     * Shows each user's photos on the Explore page.
     * @param outputData The output data.
     */
    @Override
    public void prepareSuccessView(final ExploreOutputData outputData) {
        final List<ExploreState.UserSection> sections = new ArrayList<>();
        for (String username : outputData.getUsernames()) {
            final List<ExploreState.Photo> photos = new ArrayList<>();
            for (PhotoOutputData photo : outputData.getPhotos(username)) {
                photos.add(new ExploreState.Photo(photo.getTitle(), username,
                        photo.getCelestialObject(),
                        photo.getDateTaken(), photo.getImagePath()));
            }
            sections.add(new ExploreState.UserSection(username, photos));
        }

        final ExploreState state = new ExploreState();
        state.setSections(sections);
        showExplorePage(state);
    }

    /**
     * Shows the message on the Explore page instead of photos.
     * @param errorMessage The explanation of the failure, e.g. that there is
     * nothing to explore yet.
     */
    @Override
    public void prepareFailView(final String errorMessage) {
        final ExploreState state = new ExploreState();
        state.setMessage(errorMessage);
        showExplorePage(state);
    }

    /**
     * Updates the Explore View with the given state and switches to it.
     * @param state The new explore state.
     */
    private void showExplorePage(final ExploreState state) {
        exploreViewModel.setState(state);
        exploreViewModel.notifyStateChanged();

        viewManagerModel.setState(ExploreViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
