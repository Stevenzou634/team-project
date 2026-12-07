package interface_adapter.explore;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Explore View Model: the photos to show, grouped by user,
 * or a message when there is nothing to show.
 */
public class ExploreState {
    /** The sections. */
    private List<UserSection> sections = new ArrayList<>();
    /** The message. */
    private String message;

    /**
     * Gets the sections to show, one per user.
     * @return The sections, in display order.
     */
    public List<UserSection> getSections() {
        return this.sections;
    }
    /**
     * Sets the sections to show, one per user.
     * @param providedSections The sections, in display order.
     */
    public void setSections(final List<UserSection> providedSections) {
        this.sections = providedSections;
    }

    /**
     * Gets the message to show instead of photos, e.g. when there is nothing to
     * explore.
     * @return The message, or null if photos should be shown.
     */
    public String getMessage() {
        return this.message;
    }
    /**
     * Sets the message to show instead of photos.
     * @param providedMessage The message, or null if photos should be shown.
     */
    public void setMessage(final String providedMessage) {
        this.message = providedMessage;
    }

    /**
     * One user and the photos they have shared.
     */
    public static class UserSection {
        /** The username. */
        private final String username;
        /** The photos. */
        private final List<Photo> photos;

        /**
         * Creates a UserSection with given username and photos.
         * @param providedUsername The username of the user.
         * @param providedPhotos The user's photos, newest first.
         */
        public UserSection(final String providedUsername,
                final List<Photo> providedPhotos) {
            this.username = providedUsername;
            this.photos = providedPhotos;
        }

        /**
         * Gets the username of the user.
         * @return The username of the user.
         */
        public String getUsername() {
            return this.username;
        }
        /**
         * Gets the user's photos.
         * @return The user's photos, newest first.
         */
        public List<Photo> getPhotos() {
            return this.photos;
        }
    }

    /**
     * The details of one photo, ready to be shown.
     */
    public static class Photo {
        /** The title. */
        private final String title;
        /** The username. */
        private final String username;
        /** The celestial object. */
        private final String celestialObject;
        /** The date taken. */
        private final String dateTaken;
        /** The image path. */
        private final String imagePath;

        /**
         * Creates a Photo with given title, username, celestial object, date
         * taken, and image path.
         * @param providedTitle The title of the photo.
         * @param inputProvidedUsername The username of the user who posted the
         * photo.
         * @param providedCelestialObject The name of the celestial object shown
         * in the photo.
         * @param providedDateTaken The date the photo was taken, in the format
         * YYYY-MM-DD.
         * @param providedImagePath The path of the image file.
         */
        public Photo(final String providedTitle,
                final String inputProvidedUsername,
                final String providedCelestialObject,
                     final String providedDateTaken,
                             final String providedImagePath) {
            this.title = providedTitle;
            this.username = inputProvidedUsername;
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
}
