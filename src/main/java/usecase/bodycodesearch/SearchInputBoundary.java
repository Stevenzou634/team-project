package usecase.bodycodesearch;

/**
 * Input boundary for actions related to searching for planetary codes.
 */
public interface SearchInputBoundary {

    /**
     * Executes the search use case.
     * @param searchInputData Parameters for the search.
     */
    void execute(SearchInputData searchInputData);
}
