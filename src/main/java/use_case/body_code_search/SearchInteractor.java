package use_case.body_code_search;

import java.util.Objects;

/**
 * Coordinates a body search and sends normalized results to the output
 * boundary.
 */
public class SearchInteractor implements SearchInputBoundary {
    /** The search gateway. */
    private final SearchGateway searchGateway;
    /** The output boundary. */
    private final SearchOutputBoundary outputBoundary;

    /** Creates an interactor with its output presenter and search gateway.
     * @param providedSearchGateway the search gateway
     * @param providedOutputBoundary the output boundary
     */
    public SearchInteractor(final SearchGateway providedSearchGateway,
            final SearchOutputBoundary providedOutputBoundary) {
        this.searchGateway = Objects.requireNonNull(providedSearchGateway,
                "searchGateway must not be null");
        this.outputBoundary = Objects.requireNonNull(providedOutputBoundary,
                "outputBoundary must not be null");
    }

    /**
     * Executes the search request and presents the gateway's normalized output.
     */
    @Override
    public void execute(final SearchInputData searchInputData) {
        Objects.requireNonNull(searchInputData,
                "searchInputData must not be null");
        outputBoundary.presentSearchResults(searchGateway.search(
                searchInputData));
    }
}
