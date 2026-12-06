package interface_adapter;

import interface_adapter.explore.ExploreState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Publishes one-shot requests for dialogs to the presentation layer. */
public class DialogViewModel {

    public enum MessageType {
        INFORMATION,
        ERROR
    }

    public enum RequestType {
        MESSAGE,
        PHOTO_DETAILS,
        IMAGE_SELECTION
    }

    private final List<DialogViewModelListener> listeners = new ArrayList<>();

    public void addListener(DialogViewModelListener listener) {
        listeners.add(listener);
    }

    public void requestMessage(String title, String message, MessageType messageType) {
        notifyListeners(new Request(RequestType.MESSAGE, title, message, messageType, null, null));
    }

    public void requestPhotoDetails(ExploreState.Photo photo) {
        notifyListeners(new Request(RequestType.PHOTO_DETAILS, null, null, null, photo, null));
    }

    public void requestImageSelection(Consumer<String> onImageSelected) {
        notifyListeners(new Request(RequestType.IMAGE_SELECTION, null, null, null, null, onImageSelected));
    }

    private void notifyListeners(Request request) {
        for (DialogViewModelListener listener : listeners) {
            listener.dialogRequested(request);
        }
    }

    /** Immutable presentation request emitted by this view model. */
    public static final class Request {
        private final RequestType type;
        private final String title;
        private final String message;
        private final MessageType messageType;
        private final ExploreState.Photo photo;
        private final Consumer<String> imageSelectionCallback;

        private Request(RequestType type, String title, String message,
                MessageType messageType, ExploreState.Photo photo,
                Consumer<String> imageSelectionCallback) {
            this.type = type;
            this.title = title;
            this.message = message;
            this.messageType = messageType;
            this.photo = photo;
            this.imageSelectionCallback = imageSelectionCallback;
        }

        public RequestType getType() {
            return type;
        }

        public String getTitle() {
            return title;
        }

        public String getMessage() {
            return message;
        }

        public MessageType getMessageType() {
            return messageType;
        }

        public ExploreState.Photo getPhoto() {
            return photo;
        }

        public Consumer<String> getImageSelectionCallback() {
            return imageSelectionCallback;
        }
    }
}