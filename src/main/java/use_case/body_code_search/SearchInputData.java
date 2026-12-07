package use_case.body_code_search;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable request data for a major-body or filtered small-body search. */
public class SearchInputData {

    /** Supported comparisons for a numeric search filter. */
    public enum ComparisonTypes {
        /** Matches a value smaller than the filter value. */
        LESS_THAN,
        /** Matches a value larger than the filter value. */
        GREATER_THAN,
        /** Matches a value different from the filter value. */
        NOT_EQUAL,
        /** Matches a value equal to the filter value. */
        EQUAL
    }

    /**
     * Orbital characteristics that can be used as small-body search filters.
     */
    public enum FilterParameter {
        /** The semi major axis. */
        SEMI_MAJOR_AXIS,
        /** The eccentricity. */
        ECCENTRICITY,
        /** The inclination. */
        INCLINATION,
        /** The perihelion distance. */
        PERIHELION_DISTANCE,
        /** The aphelion distance. */
        APHELION_DISTANCE,
        /** The orbital period. */
        ORBITAL_PERIOD
    }

    /** One parameter, comparison, and numeric value in a search request.
     * @param comparisonType the comparison type
     * @param parameter the parameter
     * @param value the value
     */
    public record Filter(FilterParameter parameter,
            ComparisonTypes comparisonType, float value) {
        /**
         * Creates a filter instance.
         */
        public Filter {
            Objects.requireNonNull(parameter, "parameter must not be null");
            Objects.requireNonNull(comparisonType,
                    "comparisonType must not be null");
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "filter value must be finite");
            } else if (value < 0) {
                throw new IllegalArgumentException(
                        "filter value must be non-negative");
            }
        }
    }

    /** The is major body. */
    private final boolean isMajorBody;
    /** The filters. */
    private final List<Filter> filters;

    /** Creates the default major-body search request. */
    public SearchInputData() {
        this(new SearchInputDataBuilder(true));
    }

    /** Creates request data from the supplied builder.
     * @param builder the builder
     */
    public SearchInputData(final SearchInputDataBuilder builder) {
        Objects.requireNonNull(builder, "builder must not be null");
        this.isMajorBody = builder.isMajorBody;
        this.filters = List.copyOf(builder.filters);
    }

    /** Returns whether the request searches major bodies.
     * @return whether the condition is satisfied
     */
    public boolean isMajorBody() {
        return isMajorBody;
    }
    /** Returns the immutable filters in the order they were added.
     * @return the filters
     */
    public List<Filter> getFilters() {
        return filters;
    }
    /**
     * Incrementally constructs search input data while preserving repeated
     * filters.
     */
    public static class SearchInputDataBuilder {
        /** The is major body. */
        private final boolean isMajorBody;

        /** The filters. */
        private final List<Filter> filters = new ArrayList<>();

        /** Creates a builder for the selected body category.
         * @param providedIsMajorBody the is major body
         */
        public SearchInputDataBuilder(final boolean providedIsMajorBody) {
            this.isMajorBody = providedIsMajorBody;
        }

        /**
         * Appends a filter without replacing earlier filters of the same
         * parameter.
         * @param parameter the parameter
         * @param comparisonType the comparison type
         * @param value the value
         * @return this search input data builder instance
         */
        public SearchInputDataBuilder addFilter(final FilterParameter parameter,
                                                final ComparisonTypes
                                                        comparisonType,
                                                final float value) {
            this.filters.add(new Filter(parameter, comparisonType, value));
            return this;
        }

        /** Builds an immutable snapshot of the current request.
         * @return the constructed application
         */
        public SearchInputData build() {
            return new SearchInputData(this);
        }
    }
}
