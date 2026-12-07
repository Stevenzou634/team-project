package entity;

import java.time.LocalDate;

/**
 * A photo of a celestial object shared by a user.
 */
public class Post {
    /** The title. */
    private final String title;
    /** The username. */
    private final String username;
    /** The celestial object. */
    private final String celestialObject;
    /** The date taken. */
    private final LocalDate dateTaken;
    /** The image path. */
    private final String imagePath;

    /**
     * Creates a Post with given title, username, celestial object, date taken,
     * and image path.
     * @param providedTitle The title of the photo.
     * @param providedUsername The username of the user who posted the photo.
     * @param providedCelestialObject The name of the celestial object shown in
     * the photo.
     * @param providedDateTaken The date the photo was taken.
     * @param providedImagePath The path of the image file.
     */
    public Post(final String providedTitle, final String providedUsername,
            final String providedCelestialObject,
                final LocalDate providedDateTaken,
                        final String providedImagePath) {
        this.title = providedTitle;
        this.username = providedUsername;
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
     * Gets the username of the user who posted the photo.
     * @return The username of the user who posted the photo.
     */
    public String getUsername() {
        return this.username;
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
     * @return The date the photo was taken.
     */
    public LocalDate getDateTaken() {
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
