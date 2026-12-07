package app;

import api.HorizonsCall;
import api.HorizonsSearchGateway;
import dataaccess.FilePostDataAccessObject;
import dataaccess.FileUserDataAccessObject;
import dataaccess.HorizonsEphemerisDataAccessObject;
import entity.UserFactory;
import interfaceadapter.DialogController;
import interfaceadapter.DialogViewModel;
import interfaceadapter.ViewManagerModel;
import interfaceadapter.ViewSwitchController;
import interfaceadapter.explore.ExploreController;
import interfaceadapter.explore.ExplorePresenter;
import interfaceadapter.explore.ExploreViewModel;
import interfaceadapter.getephemeris.GetEphemerisController;
import interfaceadapter.getephemeris.GetEphemerisPresenter;
import interfaceadapter.getephemeris.GetEphemerisViewModel;
import interfaceadapter.bodycodesearch.SearchViewModel;
import interfaceadapter.bodycodesearch.SearchController;
import interfaceadapter.bodycodesearch.SearchPresenter;
import interfaceadapter.bodycodesearch.BodySelectionController;
import interfaceadapter.bodycodesearch.SearchDialogController;
import interfaceadapter.loggedin.LoggedInViewModel;
import interfaceadapter.login.LoginController;
import interfaceadapter.login.LoginPresenter;
import interfaceadapter.login.LoginViewModel;
import interfaceadapter.logout.LogoutController;
import interfaceadapter.logout.LogoutPresenter;
import interfaceadapter.savedqueries.SavedQueriesController;
import interfaceadapter.savedqueries.SavedQueriesPresenter;
import interfaceadapter.savedqueries.SavedQueriesViewModel;
import interfaceadapter.signup.SignupController;
import interfaceadapter.signup.SignupPresenter;
import interfaceadapter.signup.SignupViewModel;
import interfaceadapter.upload.UploadController;
import interfaceadapter.upload.UploadPresenter;
import interfaceadapter.upload.UploadViewModel;
import usecase.getephemeris.CelestialPositionDataAccessInterface;
import usecase.getephemeris.GetEphemerisInputBoundary;
import usecase.getephemeris.GetEphemerisInteractor;
import usecase.getephemeris.GetEphemerisOutputBoundary;
import usecase.explore.ExploreInputBoundary;
import usecase.explore.ExploreInteractor;
import usecase.explore.ExploreOutputBoundary;
import usecase.login.LoginInputBoundary;
import usecase.login.LoginInteractor;
import usecase.login.LoginOutputBoundary;
import usecase.logout.LogoutInputBoundary;
import usecase.logout.LogoutInteractor;
import usecase.logout.LogoutOutputBoundary;
import usecase.savedqueries.SavedQueriesInputBoundary;
import usecase.savedqueries.SavedQueriesInteractor;
import usecase.savedqueries.SavedQueriesOutputBoundary;
import usecase.signup.SignupInputBoundary;
import usecase.signup.SignupInteractor;
import usecase.signup.SignupOutputBoundary;
import usecase.upload.UploadInputBoundary;
import usecase.upload.UploadInteractor;
import usecase.upload.UploadOutputBoundary;
import usecase.bodycodesearch.SearchInteractor;
import view.ExploreView;
import view.DialogView;
import view.LoginView;
import view.MainView;
import view.SavedQueriesView;
import view.SignupView;
import view.UploadView;
import view.UserView;
import view.ViewManager;
import view.search_dialog.MajorBodySearchView;
import view.search_dialog.SearchView;
import view.search_dialog.SmallBodySearchView;


import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.GridBagLayout;

/**
 * Builds the application by creating and wiring together all views and use
 * cases.
 */
public class AppBuilder {
    /** The card panel. */
    private final JPanel cardPanel = new JPanel();
    /** The card layout. */
    private final CardLayout cardLayout = new CardLayout();
    /** The user factory. */
    private final UserFactory userFactory = new UserFactory();
    /** The view manager model. */
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    /** The view manager. */
    private final ViewManager viewManager = new ViewManager(cardPanel,
            cardLayout, viewManagerModel);

    /** The user data access object. */
    private final FileUserDataAccessObject userDataAccessObject =
            new FileUserDataAccessObject("users.csv", userFactory);
    /** The post data access object. */
    private final FilePostDataAccessObject postDataAccessObject =
            new FilePostDataAccessObject("uploads", "/explore/mock_posts.csv");

    /** The login view model. */
    private LoginViewModel loginViewModel;
    /** The login view. */
    private LoginView loginView;
    /** The logged in view model. */
    private LoggedInViewModel loggedInViewModel;
    /** The main view. */
    private MainView mainView;
    /** The search view model. */
    private SearchViewModel searchViewModel;
    /** The major body search view. */
    private MajorBodySearchView majorBodySearchView;
    /** The small body search view. */
    private SmallBodySearchView smallBodySearchView;
    /** The user view. */
    private UserView userView;
    /** The signup view model. */
    private SignupViewModel signupViewModel;
    /** The signup view. */
    private SignupView signupView;
    /** The upload view model. */
    private UploadViewModel uploadViewModel;
    /** The upload view. */
    private UploadView uploadView;
    /** The explore view model. */
    private ExploreViewModel exploreViewModel;
    /** The explore view. */
    private ExploreView exploreView;
    /** The saved queries view model. */
    private SavedQueriesViewModel savedQueriesViewModel;
    /** The saved queries view. */
    private SavedQueriesView savedQueriesView;
    /** The get ephemeris view model. */
    private GetEphemerisViewModel getEphemerisViewModel;

    /**
     * Creates a app builder instance.
     */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    /**
     * Adds the login view.
     * @return this app builder instance
     */
    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(centered(loginView), LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the signup view.
     * @return this app builder instance
     */
    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(centered(signupView), SignupViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the main view.
     * @return this app builder instance
     */
    public AppBuilder addMainView() {
        loggedInViewModel = new LoggedInViewModel();
        getEphemerisViewModel = new GetEphemerisViewModel();

        mainView = new MainView(loggedInViewModel, getEphemerisViewModel);

        cardPanel.add(mainView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the user view. Must be called after addMainView(), since both share
     * the LoggedInViewModel.
     * @return this builder
     */
    public AppBuilder addUserView() {
        userView = new UserView(loggedInViewModel);
        cardPanel.add(centered(userView), LoggedInViewModel.USER_VIEW_NAME);
        return this;
    }

    /**
     * Adds the upload view. Must be called after addMainView(), since it reads
     * the logged-in username.
     * @return This builder.
     */
    public AppBuilder addUploadView() {
        uploadViewModel = new UploadViewModel();
        uploadView = new UploadView(uploadViewModel, loggedInViewModel);
        cardPanel.add(centered(uploadView), UploadViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the explore view.
     * @return This builder.
     */
    public AppBuilder addExploreView() {
        exploreViewModel = new ExploreViewModel();
        exploreView = new ExploreView(exploreViewModel);
        // The explore view fills the whole window, so it is not centered.
        cardPanel.add(exploreView, ExploreViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the saved queries view. Must be called after addMainView().
     * @return this builder
     */
    public AppBuilder addSavedQueriesView() {
        savedQueriesViewModel = new SavedQueriesViewModel();
        savedQueriesView = new SavedQueriesView(savedQueriesViewModel);
        cardPanel.add(savedQueriesView, SavedQueriesViewModel.VIEW_NAME);
        // Clears the displayed observations when the logged-in state changes.
        loggedInViewModel.addListener(savedQueriesViewModel::clear);
        return this;
    }

    /**
     * Connects the navigation buttons (e.g. Sign up, User, Back) to the view
     * manager.
     * @return this builder
     */
    public AppBuilder addNavigation() {
        final ViewSwitchController viewSwitchController =
                new ViewSwitchController(viewManagerModel);
        loginView.setViewSwitchController(viewSwitchController);
        mainView.setViewSwitchController(viewSwitchController);
        userView.setViewSwitchController(viewSwitchController);
        uploadView.setViewSwitchController(viewSwitchController);
        exploreView.setViewSwitchController(viewSwitchController);
        savedQueriesView.setViewSwitchController(viewSwitchController);
        return this;
    }

    /**
     * Adds the dialog.
     * @return this app builder instance
     */
    public AppBuilder addDialog() {
        final DialogViewModel dialogViewModel = new DialogViewModel();
        new DialogView(cardPanel, dialogViewModel);
        final DialogController dialogController = new DialogController(
                searchViewModel, dialogViewModel);
        mainView.setDialogController(dialogController);
        signupView.setDialogController(dialogController);
        uploadView.setDialogController(dialogController);
        exploreView.setDialogController(dialogController);
        return this;
    }

    /**
     * Adds the search dialog.
     * @return this app builder instance
     */
    public AppBuilder addSearchDialog() {
        searchViewModel = new SearchViewModel();
        SearchDialogController searchDialogController =
                new SearchDialogController(
            searchViewModel, new BodySelectionController(loggedInViewModel));
        new SearchView(searchViewModel, searchDialogController,
                majorBodySearchView, smallBodySearchView);
        return this;
    }

    /**
     * Adds the search use case.
     * @return this app builder instance
     */
    public AppBuilder addSearchUseCase() {
        SearchPresenter searchPresenter = new SearchPresenter(searchViewModel);
        SearchController searchController = new SearchController(
            new SearchInteractor(new HorizonsSearchGateway(new HorizonsCall()),
                    searchPresenter),
            searchViewModel);
        smallBodySearchView.setSearchController(searchController);
        majorBodySearchView.setSearchController(searchController);
        return this;
    }

    /**
     * Adds the major body search view.
     * @return this app builder instance
     */
    public AppBuilder addMajorBodySearchView() {
        majorBodySearchView = new MajorBodySearchView();
        return this;
    }

    /**
     * Adds the small body search view.
     * @return this app builder instance
     */
    public AppBuilder addSmallBodySearchView() {
        smallBodySearchView = new SmallBodySearchView();
        return this;
    }

    /**
     * Adds the login use case.
     * @return this app builder instance
     */
    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(viewManagerModel, loggedInViewModel,
                        loginViewModel);
        final LoginInputBoundary loginInteractor =
                new LoginInteractor(userDataAccessObject, loginOutputBoundary);

        final LoginController loginController = new LoginController(
                loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Adds the signup use case.
     * @return this app builder instance
     */
    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(viewManagerModel, signupViewModel,
                        loginViewModel);
        final SignupInputBoundary signupInteractor =
                new SignupInteractor(userDataAccessObject,
                        signupOutputBoundary, userFactory);

        final SignupController signupController = new SignupController(
                signupInteractor);
        signupView.setSignupController(signupController);
        return this;
    }

    /**
     * Adds the logout use case.
     * @return this app builder instance
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary =
                new LogoutPresenter(viewManagerModel, loggedInViewModel,
                        loginViewModel);
        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject,
                        logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(
                logoutInteractor);
        userView.setLogoutController(logoutController);
        return this;
    }

    /**
     * Adds the Upload Use Case. Must be called after addUploadView().
     * @return This builder.
     */
    public AppBuilder addUploadUseCase() {
        final UploadOutputBoundary uploadOutputBoundary = new UploadPresenter(
                uploadViewModel);
        final UploadInputBoundary uploadInteractor =
                new UploadInteractor(postDataAccessObject,
                        uploadOutputBoundary);

        final UploadController uploadController = new UploadController(
                uploadInteractor);
        uploadView.setUploadController(uploadController);
        return this;
    }

    /**
     * Adds the Explore Use Case. Must be called after addMainView() and
     * addExploreView().
     * @return This builder.
     */
    public AppBuilder addExploreUseCase() {
        final ExploreOutputBoundary exploreOutputBoundary =
                new ExplorePresenter(viewManagerModel, exploreViewModel);
        final ExploreInputBoundary exploreInteractor =
                new ExploreInteractor(postDataAccessObject,
                        exploreOutputBoundary);

        final ExploreController exploreController = new ExploreController(
                exploreInteractor);
        mainView.setExploreController(exploreController);
        return this;
    }

    /**
     * Adds the saved queries use case to the application.
     * Connects the presenter, interactor and controller to the views.
     * Must be called after addUserView() and addSavedQueriesView().
     * @return this builder
     */
    public AppBuilder addSavedQueriesUseCase() {
        final SavedQueriesOutputBoundary savedQueriesOutputBoundary =
                new SavedQueriesPresenter(
                        savedQueriesViewModel, viewManagerModel);

        final SavedQueriesInputBoundary savedQueriesInteractor =
                new SavedQueriesInteractor(
                        userDataAccessObject, savedQueriesOutputBoundary);

        final SavedQueriesController savedQueriesController =
                new SavedQueriesController(savedQueriesInteractor);

        savedQueriesView.setSavedQueriesController(savedQueriesController);
        userView.setSavedQueriesController(savedQueriesController);
        mainView.setSavedQueriesController(savedQueriesController);

        return this;
    }

    /**
     * Adds the Get Ephemeris use case. Must be called after
     * addGetEphemerisView().
     * @return this builder
     */
    public AppBuilder addGetEphemerisUseCase() {
        final HorizonsCall horizonsCall = new HorizonsCall();
        final CelestialPositionDataAccessInterface dataAccess =
                new HorizonsEphemerisDataAccessObject(horizonsCall);
        final GetEphemerisOutputBoundary outputBoundary =
                new GetEphemerisPresenter(getEphemerisViewModel);
        final GetEphemerisInputBoundary interactor = new GetEphemerisInteractor(
                dataAccess, outputBoundary);
        final GetEphemerisController controller = new GetEphemerisController(
                interactor);

        mainView.setGetEphemerisController(controller);

        return this;
    }

    /**
     * Wraps a view so it keeps its natural size and stays centered
     * when the window is resized, instead of stretching across the screen.
     * @param view the view
     * @return the resulting j panel
     */
    private static JPanel centered(final JComponent view) {
        final JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.add(view);
        return wrapper;
    }

    /**
     * Build.
     * @return the constructed application
     */
    public JFrame build() {
        final JFrame application = new JFrame("Azimuth");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
