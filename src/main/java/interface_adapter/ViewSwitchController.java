package interface_adapter;

/**
 * Switches the visible view, e.g. when the user clicks a navigation button.
 * Navigation has no business logic, so it does not go through a use case.
 */
public class ViewSwitchController {

    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a view switch controller instance.
     * @param providedViewManagerModel the view manager model
     */
    public ViewSwitchController(final ViewManagerModel
            providedViewManagerModel) {
        this.viewManagerModel = providedViewManagerModel;
    }

    /**
     * Shows the view with the given name.
     * @param viewName the name the view was registered with in the AppBuilder
     */
    public void switchTo(final String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }
}
