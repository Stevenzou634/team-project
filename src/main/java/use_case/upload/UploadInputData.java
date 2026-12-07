package use_case.upload;

/**
 * The Input Data for the Upload Use Case.
 */
public class UploadInputData {
    /** The username. */
    private final String username;
    /** The image path. */
    private final String imagePath;
    /** The title. */
    private final String title;
    /** The celestial object. */
    private final String celestialObject;
    /** The date taken. */
    private final String dateTaken;

    /**
     * Creates an UploadInputData with given username, image path, title,
     * celestial object, and date taken.
     * @param providedUsername The username of the logged-in user.
     * @param providedImagePath The path of the image file the user selected.
     * @param providedTitle The title of the photo.
     * @param providedCelestialObject The name of the celestial object shown in
     * the photo.
     * @param providedDateTaken The date the photo was taken, in the format
     * YYYY-MM-DD.
     */
    public UploadInputData(final String providedUsername,
            final String providedImagePath, final String providedTitle,
                           final String providedCelestialObject,
                                   final String providedDateTaken) {
        this.username = providedUsername;
        this.imagePath = providedImagePath;
        this.title = providedTitle;
        this.celestialObject = providedCelestialObject;
        this.dateTaken = providedDateTaken;
    }

    /**
     * Gets the username of the logged-in user.
     * @return The username of the logged-in user.
     */
    String getUsername() {
        return this.username;
    }
    /**
     * Gets the path of the image file the user selected.
     * @return The path of the image file the user selected.
     */
    String getImagePath() {
        return this.imagePath;
    }
    /**
     * Gets the title of the photo.
     * @return The title of the photo.
     */
    String getTitle() {
        return this.title;
    }
    /**
     * Gets the name of the celestial object shown in the photo.
     * @return The name of the celestial object shown in the photo.
     */
    String getCelestialObject() {
        return this.celestialObject;
    }
    /**
     * Gets the date the photo was taken, as entered by the user.
     * @return The date the photo was taken, in the format YYYY-MM-DD.
     */
    String getDateTaken() {
        return this.dateTaken;
    }
}
