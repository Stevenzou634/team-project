package use_case.explore;

/**
 * The details of one shared photo, as passed from the Explore Use Case to the
 * presenter.
 */
public class PhotoOutputData {
    /** The title. */
    private final String title;
    /** The celestial object. */
    private final String celestialObject;
    /** The date taken. */
    private final String dateTaken;
    /** The image path. */
    private final String imagePath;

    /**
     * Creates a PhotoOutputData with given title, celestial object, date taken,
     * and image path.
     * @param providedTitle The title of the photo.
     * @param providedCelestialObject The name of the celestial object shown in
     * the photo.
     * @param providedDateTaken The date the photo was taken, in the format
     * YYYY-MM-DD.
     * @param providedImagePath The path of the image file.
     */
    public PhotoOutputData(final String providedTitle,
            final String providedCelestialObject,
            final String providedDateTaken, final String providedImagePath) {
        this.title = providedTitle;
        this.celestialObject = providedCelestialObject;
        this.dateTaken = providedDateTaken;
        this.imagePath = providedImagePath;
    }

    /**
     * Gets the title of the photo.
     * @return The title of the photo.
     */
    public String getTitle() {
        return this.title;
    }
    /**
     * Gets the name of the celestial object shown in the photo.
     * @return The name of the celestial object shown in the photo.
     */
    public String getCelestialObject() {
        return this.celestialObject;
    }
    /**
     * Gets the date the photo was taken.
     * @return The date the photo was taken, in the format YYYY-MM-DD.
     */
    public String getDateTaken() {
        return this.dateTaken;
    }
    /**
     * Gets the path of the image file.
     * @return The path of the image file.
     */
    public String getImagePath() {
        return this.imagePath;
    }
}
