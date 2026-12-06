package interface_adapter.body_code_search;

import use_case.body_code_search.SearchInputBoundary;
import use_case.body_code_search.SearchInputData;

import java.util.Objects;

/** Adapts small-body search requests from the view to the search input boundary. */
public class SearchController {
	private final SearchInputBoundary searchUseCaseInteractor;
	private final SearchViewModel searchViewModel;

	/** Creates a controller for the search interactor. */
	public SearchController(SearchInputBoundary searchUseCaseInteractor) {
		this(searchUseCaseInteractor, null);
	}

	/** Creates a controller that publishes search lifecycle transitions. */
	public SearchController(SearchInputBoundary searchUseCaseInteractor,
			SearchViewModel searchViewModel) {
		this.searchUseCaseInteractor = Objects.requireNonNull(
				searchUseCaseInteractor, "searchUseCaseInteractor must not be null");
		this.searchViewModel = searchViewModel;
	}

	/** Submits the provided search request to the use case. */
	public void execute(SearchInputData searchInputData) {
		if (searchViewModel != null) {
			searchViewModel.setState(searchViewModel.getState().startSearching());
			searchViewModel.notifyStateChanged();
		}
		try {
			searchUseCaseInteractor.execute(searchInputData);
		} catch (RuntimeException exception) {
			if (searchViewModel != null) {
				searchViewModel.setState(searchViewModel.getState().searchFailed());
				searchViewModel.notifyStateChanged();
			}
			throw exception;
		}
	}
}
