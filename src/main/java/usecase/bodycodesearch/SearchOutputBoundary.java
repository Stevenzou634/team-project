package usecase.bodycodesearch;

/**
 * Output port through which the search use case presents normalized results.
 */
public interface SearchOutputBoundary {
    /** Sends search results to the presentation layer.
     * @param outputData the output data
     */
    void presentSearchResults(SearchOutputData outputData);
}
