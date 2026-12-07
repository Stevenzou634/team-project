package view;

import interface_adapter.ViewManagerModel;

import interface_adapter.ViewManagerModelListener;
import javax.swing.JPanel;
import java.awt.CardLayout;


/**
 * The View Manager for the program. It listens for property change events
 * in the ViewManagerModel and updates which View should be visible.
 */
public class ViewManager implements ViewManagerModelListener {
    /** The card layout. */
    private final CardLayout cardLayout;
    /** The views. */
    private final JPanel views;
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a view manager instance.
     * @param providedViews the views
     * @param providedCardLayout the card layout
     * @param providedViewManagerModel the view manager model
     */
    public ViewManager(final JPanel providedViews,
            final CardLayout providedCardLayout,
            final ViewManagerModel providedViewManagerModel) {
        this.views = providedViews;
        this.cardLayout = providedCardLayout;
        this.viewManagerModel = providedViewManagerModel;
        this.viewManagerModel.addListener(this);
    }


    /**
     * View changed.
     */
    @Override
    public void viewChanged() {
        cardLayout.show(views, viewManagerModel.getCurrentViewName());
    }
}
