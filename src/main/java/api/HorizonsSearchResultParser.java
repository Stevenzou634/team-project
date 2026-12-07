package api;

import use_case.body_code_search.SearchOutputData;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses fixed-width body-search results returned by the Horizons API. */
public final class HorizonsSearchResultParser {
    /** The body row. */
    private static final Pattern BODY_ROW = Pattern.compile(
            "^\\s*-?\\d+\\s+.*$");

    private HorizonsSearchResultParser() {
    }

    /** Converts a raw Horizons response into normalized table data.
     * @param response the response
     * @param majorBody the major body
     * @param filterCodes the filter codes
     * @return the parsed result
     */
    public static SearchOutputData parse(final String response,
            final boolean majorBody, final List<String> filterCodes) {
        Objects.requireNonNull(response, "response must not be null");
        Objects.requireNonNull(filterCodes, "filterCodes must not be null");

        String resultText = unwrapResponse(response);
        String[] lines = resultText.split("\\R", -1);
        int headerIndex = findHeader(lines, majorBody);
        if (headerIndex < 0) {
            return emptyResults(filterCodes);
        }
        String header = lines[headerIndex];
        int idStart = header.indexOf(majorBody ? "ID#" : "Record #");
        int nameStart = header.indexOf("Name");
        int designationStart = majorBody
                ? header.indexOf("Designation",
                        nameStart < 0 ? 0 : nameStart + "Name".length())
                : header.indexOf("Primary Desig");

        List<ColumnStart> outputColumns = new ArrayList<>();
        List<Integer> allColumnStarts = new ArrayList<>();
        addBoundary(allColumnStarts, idStart);
        addBoundary(allColumnStarts, header.indexOf("Epoch-yr"));
        addBoundary(allColumnStarts, designationStart);
        addBoundary(allColumnStarts, nameStart);
        addBoundary(allColumnStarts, header.indexOf("IAU/aliases/other"));

        outputColumns.add(new ColumnStart("ID", idStart));
        if (nameStart >= 0) {
            outputColumns.add(new ColumnStart("Name", nameStart));
        }
        outputColumns.add(new ColumnStart("Primary Designation",
                designationStart));

        int filterSearchStart = nameStart >= 0 ? nameStart + "Name".length(
                ) : Math.max(0, designationStart);
        for (String filterCode : filterCodes) {
            int filterStart = findHeaderToken(header, filterCode,
                    filterSearchStart);
            outputColumns.add(new ColumnStart(filterCode, filterStart));
            addBoundary(allColumnStarts, filterStart);
        }

        allColumnStarts.sort(Comparator.naturalOrder());
        List<String> columnLabels = outputColumns.stream().map(
                ColumnStart::label).toList();
        List<List<String>> rows = parseRows(lines, headerIndex, outputColumns,
                allColumnStarts);
        return new SearchOutputData(columnLabels, rows);
    }

    /**
     * Reads body rows using the fixed-width boundaries declared by the response
     * header.
     * @param lines the lines
     * @param headerIndex the header index
     * @param outputColumns the output columns
     * @param allColumnStarts the all column starts
     * @return the parsed rows
     */
    private static List<List<String>> parseRows(final String[] lines,
            final int headerIndex,
                                                 final List<ColumnStart>
                                                         outputColumns,
                                                 final List<Integer>
                                                         allColumnStarts) {
        int separatorIndex = findSeparator(lines, headerIndex + 1);
        if (separatorIndex < 0) {
            return List.of();
        }
        List<List<String>> rows = new ArrayList<>();
        for (int lineIndex = separatorIndex + 1; lineIndex < lines
                .length; lineIndex++) {
            String line = lines[lineIndex];
            if (!BODY_ROW.matcher(line).matches()) {
                continue;
            }

            List<String> row = new ArrayList<>();
            for (ColumnStart column : outputColumns) {
                if (column.start() < 0) {
                    row.add("");
                    continue;
                }
                int end = allColumnStarts.stream()
                        .filter(start -> start > column.start())
                        .mapToInt(Integer::intValue)
                        .min()
                        .orElse(line.length());
                int start = Math.min(column.start(), line.length());
                int safeEnd = Math.min(Math.max(start, end), line.length());
                row.add(line.substring(start, safeEnd).trim());
            }
            rows.add(row);
        }
        return rows;
    }

    /** Finds the major-body or small-body table header.
     * @param lines the lines
     * @param majorBody the major body
     * @return the resulting int
     */
    private static int findHeader(final String[] lines,
            final boolean majorBody) {
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index];
            if (majorBody && line.contains("ID#") && line.contains(
                    "Designation")) {
                return index;
            }
            if (!majorBody && line.contains("Record #") && line.contains(
                    "Primary Desig")) {
                return index;
            }
        }
        return -1;
    }

    /** Finds the dashed fixed-width column separator after a header.
     * @param lines the lines
     * @param startIndex the start index
     * @return the resulting int
     */
    private static int findSeparator(final String[] lines,
            final int startIndex) {
        for (int index = startIndex; index < lines.length; index++) {
            String trimmed = lines[index].trim();
            if (trimmed.contains("---") && trimmed.matches("[-\\s]+")) {
                return index;
            }
        }
        return -1;
    }

    /** Finds an exact shorthand column label after the body identity columns.
     * @param header the header
     * @param token the token
     * @param startIndex the start index
     * @return the resulting int
     */
    private static int findHeaderToken(final String header, final String token,
            final int startIndex) {
        Pattern tokenPattern = Pattern.compile("(?<!\\S)" + Pattern.quote(
                token) + "(?!\\S)");
        Matcher matcher = tokenPattern.matcher(header);
        matcher.region(Math.max(0, startIndex), header.length());
        return matcher.find() ? matcher.start() : -1;
    }

    /** Extracts the result text from the Horizons JSON envelope when present.
     * @param response the response
     * @return the resulting string
     */
    private static String unwrapResponse(final String response) {
        String trimmed = response.trim();
        if (!trimmed.startsWith("{")) {
            return response;
        }
        try {
            JSONObject json = new JSONObject(trimmed);
            return json.optString("result", response);
        } catch (JSONException exception) {
            return response;
        }
    }

    /**
     * Creates the standard empty table schema while retaining requested filter
     * columns.
     * @param filterCodes the filter codes
     * @return the resulting search output data
     */
    private static SearchOutputData emptyResults(
            final List<String> filterCodes) {
        List<String> columns = new ArrayList<>(List.of("ID", "Name",
                "Primary Designation"));
        columns.addAll(filterCodes);
        return new SearchOutputData(columns, List.of());
    }

    /** Adds a valid column offset to the list used to split fixed-width rows.
     * @param starts the starts
     * @param start the start
     */
    private static void addBoundary(final List<Integer> starts,
            final int start) {
        if (start >= 0) {
            starts.add(start);
        }
    }

    /**
     * Associates an output label with its source offset in the response header.
     * @param label the label
     * @param start the start
     */
    private record ColumnStart(String label, int start) {
    }
}
