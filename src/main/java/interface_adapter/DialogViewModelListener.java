package interface_adapter;

/** Receives one-shot dialog presentation requests. */
public interface DialogViewModelListener {
    void dialogRequested(DialogViewModel.Request request);
}