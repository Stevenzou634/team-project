package interface_adapter;

/** Receives one-shot dialog presentation requests. */
public interface DialogViewModelListener {
    /**
     * Dialog requested.
     * @param request the request
     */
    void dialogRequested(DialogViewModel.Request request);
}
