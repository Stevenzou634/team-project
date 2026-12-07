package interface_adapter.body_code_search;

import use_case.body_code_search.SearchInputBoundary;
import use_case.body_code_search.SearchInputData;

import java.util.Objects;

/**
 * Adapts small-body search requests from the view to the search input boundary.
 */
public class SearchController {
    /** The search use case interactor. */
    private final SearchInputBoundary searchUseCaseInteractor;
    /** The search view model. */
    private final SearchViewModel searchViewModel;

    /** Creates a controller for the search interactor.
     * @param providedSearchUseCaseInteractor the search use case interactor
     */
    public SearchController(final SearchInputBoundary
            providedSearchUseCaseInteractor) {
        this(providedSearchUseCaseInteractor, null);
    }

    /** Creates a controller that publishes search lifecycle transitions.
     * @param inputProvidedSearchUseCaseInteractor the search use case
     * interactor
     * @param providedSearchViewModel the search view model
     */
    public SearchController(final SearchInputBoundary
            inputProvidedSearchUseCaseInteractor,
            final SearchViewModel providedSearchViewModel) {
        this.searchUseCaseInteractor = Objects.requireNonNull(
                inputProvidedSearchUseCaseInteractor,
                        "searchUseCaseInteractor must not be null");
        this.searchViewModel = providedSearchViewModel;
    }

    /** Submits the provided search request to the use case.
     * @param searchInputData the search input data
     */
    public void execute(final SearchInputData searchInputData) {
        if (searchViewModel != null) {
            searchViewModel.setState(searchViewModel.getState().startSearching(
                    ));
            searchViewModel.notifyStateChanged();
        }
        try {
            searchUseCaseInteractor.execute(searchInputData);
        } catch (RuntimeException exception) {
            if (searchViewModel != null) {
                searchViewModel.setState(searchViewModel.getState()
                        .searchFailed());
                searchViewModel.notifyStateChanged();
            }
            throw exception;
        }
    }
}
