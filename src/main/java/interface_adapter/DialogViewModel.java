package interface_adapter;

import interface_adapter.explore.ExploreState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Publishes one-shot requests for dialogs to the presentation layer. */
public class DialogViewModel {

    public enum MessageType {
        /** The information. */
        INFORMATION,
        /** The error. */
        ERROR
    }

    public enum RequestType {
        /** The message. */
        MESSAGE,
        /** The photo details. */
        PHOTO_DETAILS,
        /** The image selection. */
        IMAGE_SELECTION
    }

    /** The listeners. */
    private final List<DialogViewModelListener> listeners = new ArrayList<>();

    /**
     * Adds the listener.
     * @param listener the listener
     */
    public void addListener(final DialogViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Request message.
     * @param title the title
     * @param message the message
     * @param messageType the message type
     */
    public void requestMessage(final String title, final String message,
            final MessageType messageType) {
        notifyListeners(new Request(RequestType.MESSAGE, title, message,
                messageType, null, null));
    }

    /**
     * Request photo details.
     * @param photo the photo
     */
    public void requestPhotoDetails(final ExploreState.Photo photo) {
        notifyListeners(new Request(RequestType.PHOTO_DETAILS, null, null,
                null, photo, null));
    }

    /**
     * Request image selection.
     * @param onImageSelected the on image selected
     */
    public void requestImageSelection(final Consumer<String> onImageSelected) {
        notifyListeners(new Request(RequestType.IMAGE_SELECTION, null, null,
                null, null, onImageSelected));
    }

    private void notifyListeners(final Request request) {
        for (DialogViewModelListener listener : listeners) {
            listener.dialogRequested(request);
        }
    }

    /** Immutable presentation request emitted by this view model. */
    public static final class Request {
        /** The type. */
        private final RequestType type;
        /** The title. */
        private final String title;
        /** The message. */
        private final String message;
        /** The message type. */
        private final MessageType messageType;
        /** The photo. */
        private final ExploreState.Photo photo;
        /** The image selection callback. */
        private final Consumer<String> imageSelectionCallback;

        private Request(final RequestType providedType,
                final String providedTitle, final String providedMessage,
                final MessageType providedMessageType,
                        final ExploreState.Photo providedPhoto,
                final Consumer<String> providedImageSelectionCallback) {
            this.type = providedType;
            this.title = providedTitle;
            this.message = providedMessage;
            this.messageType = providedMessageType;
            this.photo = providedPhoto;
            this.imageSelectionCallback = providedImageSelectionCallback;
        }

        /**
         * Returns the type.
         * @return the type
         */
        public RequestType getType() {
            return type;
        }
        /**
         * Returns the title.
         * @return the title
         */
        public String getTitle() {
            return title;
        }
        /**
         * Returns the message.
         * @return the message
         */
        public String getMessage() {
            return message;
        }
        /**
         * Returns the message type.
         * @return the message type
         */
        public MessageType getMessageType() {
            return messageType;
        }
        /**
         * Returns the photo.
         * @return the photo
         */
        public ExploreState.Photo getPhoto() {
            return photo;
        }
        /**
         * Returns the image selection callback.
         * @return the image selection callback
         */
        public Consumer<String> getImageSelectionCallback() {
            return imageSelectionCallback;
        }
    }
}
