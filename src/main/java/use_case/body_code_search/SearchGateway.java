package use_case.body_code_search;

/**
 * Port used by the search use case to retrieve and normalize body-search
 * results.
 */
public interface SearchGateway {
    /** Executes a search request and returns normalized tabular results.
     * @param inputData the input data
     * @return the resulting search output data
     */
    SearchOutputData search(SearchInputData inputData);
}
