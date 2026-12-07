package use_case.body_code_search;

import java.util.List;
import java.util.Objects;

/** Immutable table data prepared by the search use case for presentation. */
public class SearchOutputData {
    /** The column labels. */
    private final List<String> columnLabels;
    /** The rows. */
    private final List<List<String>> rows;

    /** Creates output data with the given column labels and rows.
     * @param providedColumnLabels the column labels
     * @param providedRows the rows
     */
    public SearchOutputData(final List<String> providedColumnLabels,
            final List<List<String>> providedRows) {
        Objects.requireNonNull(providedColumnLabels,
                "columnLabels must not be null");
        Objects.requireNonNull(providedRows, "rows must not be null");
        this.columnLabels = List.copyOf(providedColumnLabels);
        this.rows = providedRows.stream().map(List::copyOf).toList();
        if (this.rows.stream().anyMatch(row -> row.size() != this.columnLabels
                .size())) {
            throw new IllegalArgumentException(
                    "each row must match the column count");
        }
    }

    /** Returns the result table's column labels in display order.
     * @return the column labels
     */
    public List<String> getColumnLabels() {
        return columnLabels;
    }
    /** Returns immutable rows whose values correspond to the column labels.
     * @return the rows
     */
    public List<List<String>> getRows() {
        return rows;
    }
    /** Returns whether the search produced at least one body.
     * @return whether the condition is satisfied
     */
    public boolean hasResults() {
        return !rows.isEmpty();
    }
}
