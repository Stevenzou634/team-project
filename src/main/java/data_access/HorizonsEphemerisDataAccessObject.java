package data_access;

import api.HorizonsCallBoundary;
import entity.EphemerisData;
import entity.ObserverLocation;
import use_case.get_ephemeris.CelestialPositionDataAccessInterface;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HorizonsEphemerisDataAccessObject implements
        CelestialPositionDataAccessInterface {
    /** Max fraction digits. */
    private static final int MAX_FRACTION_DIGITS = 9;

    /** Table marker length. */
    private static final int TABLE_MARKER_LENGTH = 5;

    /** Min column count. */
    private static final int MIN_COLUMN_COUNT = 5;

    /** Azimuth column. */
    private static final int AZIMUTH_COLUMN = 3;

    /** Altitude column. */
    private static final int ALTITUDE_COLUMN = 4;


    /** The input format. */
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneOffset.UTC);

        /** The response format. */
        private static final DateTimeFormatter RESPONSE_FORMAT =
                new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MMM-dd HH:mm")
            .optionalStart()
            .appendPattern(":ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 1, MAX_FRACTION_DIGITS,
                    true)
            .optionalEnd()
            .optionalEnd()
            .toFormatter(Locale.ENGLISH);

    /** The horizons call. */
    private final HorizonsCallBoundary horizonsCall;

    /**
     * Creates a horizons ephemeris data access object instance.
     * @param providedHorizonsCall the horizons call
     */
    public HorizonsEphemerisDataAccessObject(
            final HorizonsCallBoundary providedHorizonsCall) {
        this.horizonsCall = providedHorizonsCall;
    }

    /**
     * Returns the ephemeris.
     * @param objectName the object name
     * @param location the location
     * @param startTime the start time
     * @param endTime the end time
     * @return the ephemeris
     */
    @Override
    public List<EphemerisData> getEphemeris(
            final String objectName,
            final ObserverLocation location,
            final Instant startTime,
            final Instant endTime) {

        String rawData = horizonsCall.getEphemerisData(
                objectName,
                INPUT_FORMAT.format(startTime),
                INPUT_FORMAT.format(endTime),
                String.valueOf(location.getLongitude()),
                String.valueOf(location.getLatitude())
        );

        return parseEphemeris(rawData, objectName, location);
    }

    /**
     * Converts NASA Horizons CSV observations into EphemerisData.
     * @param rawData the raw Horizons API response
     * @param objectName the Horizons object identifier
     * @param location the observer's location
     * @return the parsed ephemeris observations
     */
    private List<EphemerisData> parseEphemeris(
            final String rawData,
            final String objectName,
            final ObserverLocation location) {

        List<EphemerisData> results = new ArrayList<>();

        int start = rawData.indexOf("$$SOE");
        int end = rawData.indexOf("$$EOE");

        if (start == -1 || end <= start) {
            throw new IllegalArgumentException("Invalid ephemeris response.");
        }

        String table = rawData.substring(start + TABLE_MARKER_LENGTH, end);
        String[] lines = table.split("\\R");

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            String[] columns = line.split(",", -1);

            if (columns.length < MIN_COLUMN_COUNT) {
                throw new IllegalArgumentException(
                        "Invalid ephemeris observation: " + line);
            }

            String date = columns[0].trim();

            LocalDateTime dateTime = LocalDateTime.parse(date, RESPONSE_FORMAT);

            int timestamp = Math.toIntExact(dateTime.toEpochSecond(ZoneOffset
                    .UTC));

            float azimuth = Float.parseFloat(columns[AZIMUTH_COLUMN].trim());

            float altitude = Float.parseFloat(columns[ALTITUDE_COLUMN].trim());

            EphemerisData observation = new EphemerisData(
                    objectName,
                    timestamp,
                    (float) location.getLongitude(),
                    (float) location.getLatitude(),
                    azimuth,
                    altitude
            );

            results.add(observation);
        }

        return results;
    }
}
