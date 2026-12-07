package interface_adapter.logged_in;

/**
 * The State information representing the logged-in user.
 */
public class LoggedInState {

    /** The username. */
    private String username = "";
    /** The selected body. */
    private SelectedBody selectedBody;

    /**
     * Creates a logged in state instance.
     * @param copy the copy
     */
    public LoggedInState(final LoggedInState copy) {
        username = copy.username;
        selectedBody = copy.selectedBody;
    }

    // Because of the previous copy constructor, the default constructor must be
    // explicit.
    /**
     * Creates a logged in state instance.
     */
    public LoggedInState() {

    }

    /**
     * Returns the username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    /**
     * Updates the username.
     * @param providedUsername the username
     */
    public void setUsername(final String providedUsername) {
        this.username = providedUsername;
    }

    /**
     * Returns the selected body.
     * @return the selected body
     */
    public SelectedBody getSelectedBody() {
        return selectedBody;
    }
    /**
     * Updates the selected body.
     * @param providedSelectedBody the selected body
     */
    public void setSelectedBody(final SelectedBody providedSelectedBody) {
        this.selectedBody = providedSelectedBody;
    }

    /**
     * Returns the selected object id.
     * @return the selected object id
     */
    public String getSelectedObjectId() {
        if (selectedBody == null) {
            return "";
        }
        return selectedBody.id();
    }

    /**
     * Returns the selected object name.
     * @return the selected object name
     */
    public String getSelectedObjectName() {
        if (selectedBody == null) {
            return "";
        }
        return selectedBody.nameOrDesignation();
    }
}
