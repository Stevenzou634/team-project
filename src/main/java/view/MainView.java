package view;

import interface_adapter.DialogController;
import interface_adapter.ViewSwitchController;
import interface_adapter.get_ephemeris.GetEphemerisController;
import interface_adapter.get_ephemeris.GetEphemerisState;
import interface_adapter.get_ephemeris.GetEphemerisViewModel;
import interface_adapter.explore.ExploreController;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.upload.UploadViewModel;
import interface_adapter.saved_queries.SavedQueriesController;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/**
 * The main view of the app, shown after the user logs in.
 * The top bar holds the title and the button to the user view;
 * the content panel in the middle holds the search features.
 */
public class MainView extends JPanel implements LoggedInViewModelListener {

    private static final float TITLE_FONT_SCALE = 1.5f;
    private static final int PADDING = 16;

    private final LoggedInViewModel loggedInViewModel;
    private final JLabel username = new JLabel();
    private final JButton exploreButton = new JButton("Explore");
    private final JButton uploadButton = new JButton("Upload");
    private final JButton bodyCodeSearchButton = new JButton("Body Code Search");
    private final JButton userButton = new JButton("User");
    private final JPanel contentPanel = new JPanel();

    private ViewSwitchController viewSwitchController;
    private DialogController dialogController;
    private ExploreController exploreController;

    private final GetEphemerisViewModel ephemerisViewModel;

    private final ZoneId systemTimeZone = ZoneId.systemDefault();

    private final JLabel selectedObjectLabel =
            new JLabel("No object selected");

    private final CoordinateInput longitudeInput = new CoordinateInput(180, "E", "W");
    private final CoordinateInput latitudeInput = new CoordinateInput(90, "N", "S");
    private final DateTimeSelector startTimeInput =
            new DateTimeSelector(ZonedDateTime.now(systemTimeZone));
    private final DateTimeSelector endTimeInput =
            new DateTimeSelector(ZonedDateTime.now(systemTimeZone).plusDays(1));

    private final EphemerisResultsPanel ephemerisResultsPanel;
    private final JButton searchButton = new JButton("Get Ephemeris");

    private GetEphemerisController ephemerisController;
    private String previousSelectedObjectId;

    public MainView(LoggedInViewModel loggedInViewModel,
                    GetEphemerisViewModel ephemerisViewModel) {
        this.loggedInViewModel = loggedInViewModel;
        ephemerisResultsPanel = new EphemerisResultsPanel(loggedInViewModel);
        this.loggedInViewModel.addListener(this);

        // Subscribe to ephemeris result updates.
        this.ephemerisViewModel = ephemerisViewModel;
        this.ephemerisViewModel.addViewModelListener(() -> SwingUtilities.invokeLater(this::updateResults));

        final JLabel title = new JLabel("Azimuth");
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize() * TITLE_FONT_SCALE));

        final JPanel userArea = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userArea.add(exploreButton);
        userArea.add(uploadButton);
        userArea.add(username);
        userArea.add(userButton);

        final JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        topBar.add(title, BorderLayout.WEST);
        topBar.add(userArea, BorderLayout.EAST);

        // Search features (Use Cases 4 and 5) are added to this panel.
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        // Get Ephemeris input fields.
        final JPanel inputPanel = new JPanel(new GridBagLayout());
        final JPanel selectedBodyPanel = new JPanel(new BorderLayout(13, 0));
        selectedBodyPanel.add(selectedObjectLabel, BorderLayout.CENTER);
        selectedBodyPanel.add(bodyCodeSearchButton, BorderLayout.EAST);
        addInputRow(inputPanel, 0, new JLabel("Selected Body:"), selectedBodyPanel);
        addInputRow(inputPanel, 1, new JLabel("Latitude:"), latitudeInput);
        addInputRow(inputPanel, 2, new JLabel("Longitude:"), longitudeInput);
        addInputRow(inputPanel, 3, new JLabel("Start Time:"), startTimeInput);
        addInputRow(inputPanel, 4, new JLabel("End Time:"), endTimeInput);
        final GridBagConstraints rightSideSpace = new GridBagConstraints();
        rightSideSpace.gridx = 2;
        rightSideSpace.gridy = 0;
        rightSideSpace.gridheight = 5;
        rightSideSpace.weightx = 1;
        rightSideSpace.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(Box.createHorizontalGlue(), rightSideSpace);

        final JPanel ephemerisInputPanel = new JPanel(new BorderLayout(5, 5));

        ephemerisInputPanel.add(inputPanel, BorderLayout.CENTER);
        ephemerisInputPanel.add(searchButton, BorderLayout.SOUTH);

        final JPanel ephemerisPanel = new JPanel(new BorderLayout(10, 10));

        ephemerisPanel.add(ephemerisInputPanel, BorderLayout.NORTH);
        ephemerisPanel.add(ephemerisResultsPanel, BorderLayout.CENTER);

        ephemerisPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(ephemerisPanel);

        // Explore goes through its use case, so the latest photos are loaded every time.
        exploreButton.addActionListener(evt -> exploreController.execute());
        uploadButton.addActionListener(evt -> viewSwitchController.switchTo(UploadViewModel.VIEW_NAME));
        userButton.addActionListener(evt -> viewSwitchController.switchTo(LoggedInViewModel.USER_VIEW_NAME));
        bodyCodeSearchButton.addActionListener(evt -> dialogController.activateDialog());

        // Get Ephemeris search action.
        searchButton.addActionListener(evt -> executeSearch());

        this.setLayout(new BorderLayout());
        this.add(topBar, BorderLayout.NORTH);
        this.add(contentPanel, BorderLayout.CENTER);

        updateSelectedObject();
    }

    private static void addInputRow(JPanel inputPanel, int row, Component label, Component input) {
        final GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_START;
        labelConstraints.insets = new Insets(2, 0, 2, 16);
        inputPanel.add(label, labelConstraints);

        final GridBagConstraints inputConstraints = new GridBagConstraints();
        inputConstraints.gridx = 1;
        inputConstraints.gridy = row;
        inputConstraints.anchor = GridBagConstraints.LINE_START;
        inputConstraints.insets = new Insets(2, 0, 2, 0);
        inputPanel.add(input, inputConstraints);
    }

    /**
    * Connects the saved queries controller to the results table.
     * @param controller The controller used to save observations.
     */
    public void setSavedQueriesController(SavedQueriesController controller) {
                ephemerisResultsPanel.setSavedQueriesController(controller);
    }

    public void setGetEphemerisController(GetEphemerisController controller) {
        this.ephemerisController = controller;
    }

    /**
     * Sets the controller used when the user clicks Explore.
     * @param exploreController The controller for the Explore Use Case.
     */
    public void setExploreController(ExploreController exploreController) {
        this.exploreController = exploreController;
    }

    public void setViewSwitchController(ViewSwitchController viewSwitchController) {
        this.viewSwitchController = viewSwitchController;
    }

    public void setDialogController(DialogController dialogController) {
        this.dialogController = dialogController;
    }

    /**
     * The logged-in state was updated.
     */
    @Override
    public void stateChanged() {
        final LoggedInState state = loggedInViewModel.getState();
        username.setText(state.getUsername());

        // Also refresh the selected celestial object.
        if (SwingUtilities.isEventDispatchThread()) {
            updateSelectedObject();
        }
        else {
            SwingUtilities.invokeLater(this::updateSelectedObject);
        }
    }

    /**
     * Updates the selected celestial object.
     */
    private void updateSelectedObject() {
        final String objectId =
                loggedInViewModel.getState().getSelectedObjectId();

        final String objectName =
                loggedInViewModel.getState().getSelectedObjectName();

        ephemerisResultsPanel.clearIfSearchChanged();

        // Clear previous results only when a different object is selected.
        if (!Objects.equals(previousSelectedObjectId, objectId)) {
            ephemerisResultsPanel.clear();
            previousSelectedObjectId = objectId;
        }

        if (objectId == null || objectId.isBlank()) {
            selectedObjectLabel.setText("No object selected");
        }
        else {
            selectedObjectLabel.setText(objectName + " (" + objectId + ")");
        }
    }

    /**
     * Executes the Get Ephemeris use case.
     */
    private void executeSearch() {
        try {
            final String objectId =
                    loggedInViewModel.getState().getSelectedObjectId();

            if (objectId == null || objectId.isBlank()) {
                dialogController.showErrorMessage("Ephemeris", "Please select a celestial object first.");
                return;
            }

            final double longitude = longitudeInput.getDecimalDegrees();
            final double latitude = latitudeInput.getDecimalDegrees();
            final ZonedDateTime startTime = startTimeInput.getDateTime();
            final ZonedDateTime endTime = endTimeInput.getDateTime();

            ephemerisResultsPanel.beginSearch(objectId);
            searchButton.setEnabled(false);
            ephemerisResultsPanel.setStatus("Retrieving ephemeris data...");

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    ephemerisController.execute(
                            objectId, longitude, latitude, startTime, endTime);
                    return null;
                }

                @Override
                protected void done() {
                    searchButton.setEnabled(true);

                    try {
                        get();
                        ephemerisResultsPanel.finishSearch();
                    }
                    catch (InterruptedException ex) {
                        ephemerisResultsPanel.clear();
                        Thread.currentThread().interrupt();
                        ephemerisResultsPanel.setStatus("Search interrupted.");
                    }
                    catch (ExecutionException ex) {
                        ephemerisResultsPanel.clear();
                        ephemerisResultsPanel.setStatus(
                                "Error retrieving ephemeris data: "
                                        + ex.getCause().getMessage());
                    }
                }
            }.execute();
        }
        catch (NumberFormatException | DateTimeParseException ex) {
            dialogController.showErrorMessage(
                "Ephemeris", "Enter valid coordinates and times (yyyy-MM-dd HH:mm, UTC).");
        }
    }

    /**
     * Updates the displayed ephemeris results.
     */
    private void updateResults() {
        final GetEphemerisState state = ephemerisViewModel.getState();

        if (state.getEphemerisError() != null) {
            ephemerisResultsPanel.clear();
            ephemerisResultsPanel.setStatus(state.getEphemerisError());
            return;
        }

        ephemerisResultsPanel.setObservations(state.getEphemerisData());
    }

    private static final class CoordinateInput extends JPanel {
        private final int maximumDegrees;
        private final ClampedNumberField degrees;
        private final ClampedNumberField minutes = new ClampedNumberField(0, 0, 59, 2);
        private final ClampedNumberField seconds = new ClampedNumberField(0, 0, 59, 2);
        private final JComboBox<String> hemisphere;

        private CoordinateInput(int maximumDegrees, String positiveHemisphere,
                                String negativeHemisphere) {
            this.maximumDegrees = maximumDegrees;
            this.degrees = new ClampedNumberField(0, 0, maximumDegrees, 3);
            this.hemisphere = new JComboBox<>(new String[]{positiveHemisphere, negativeHemisphere});

            setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
            add(degrees);
            add(new JLabel("deg"));
            add(minutes);
            add(new JLabel("min"));
            add(seconds);
            add(new JLabel("sec"));
            add(hemisphere);

            degrees.addActionListener(event -> clampSubdegreesAtLimit());
            degrees.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    clampSubdegreesAtLimit();
                }
            });
        }

        private double getDecimalDegrees() {
            final int degreeValue = degrees.getValue();
            clampSubdegreesAtLimit();
            final int minuteValue = minutes.getValue();
            final int secondValue = seconds.getValue();

            final double magnitude = degreeValue + minuteValue / 60.0 + secondValue / 3600.0;
            return hemisphere.getSelectedIndex() == 0 ? magnitude : -magnitude;
        }

        private void clampSubdegreesAtLimit() {
            if (degrees.getValue() == maximumDegrees) {
                minutes.setValue(0);
                seconds.setValue(0);
            }
        }
    }

    private static final class DateTimeSelector extends JPanel {
        private static final int FIRST_YEAR = 1900;
        private static final int LAST_YEAR = 2100;

        private final ClampedNumberField year =
                new ClampedNumberField(ZonedDateTime.now(ZoneId.systemDefault()).getYear(), FIRST_YEAR, LAST_YEAR, 4);
        private final ClampedNumberField month = new ClampedNumberField(1, 1, 12, 2);
        private final ClampedNumberField day = new ClampedNumberField(1, 1, 31, 2);
        private final ClampedNumberField hour = new ClampedNumberField(0, 0, 23, 2);
        private final ClampedNumberField minute = new ClampedNumberField(0, 0, 59, 2);
        private final ClampedNumberField second = new ClampedNumberField(0, 0, 59, 2);
        private final JComboBox<ZoneId> zone = new JComboBox<>();

        private DateTimeSelector(ZonedDateTime initialValue) {
            setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            year.setValue(initialValue.getYear());
            month.setValue(initialValue.getMonthValue());
            day.setValue(initialValue.getDayOfMonth());
            hour.setValue(initialValue.getHour());
            minute.setValue(initialValue.getMinute());
            second.setValue(initialValue.getSecond());

            zone.addItem(initialValue.getZone());
            ZoneId.getAvailableZoneIds().stream()
                    .filter(id -> !initialValue.getZone().getId().equals(id))
                    .sorted()
                    .map(ZoneId::of)
                    .forEach(zone::addItem);
            zone.setSelectedItem(initialValue.getZone());
            zone.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    final JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                    if (value instanceof ZoneId zoneId) {
                        label.setText(formatZoneWithOffset(zoneId));
                    }
                    return label;
                }
            });
            zone.setMaximumRowCount(12);

            year.addActionListener(event -> updateDayRange());
            month.addActionListener(event -> updateDayRange());
            year.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    updateDayRange();
                }
            });
            month.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    updateDayRange();
                }
            });
            updateDayRange();

            addChoice("Year", year, 76);
            addChoice("Month", month, 58);
            addChoice("Day", day, 52);
            addChoice("Hour", hour, 52);
            addChoice("Minute", minute, 58);
            addChoice("Second", second, 58);
            addChoice("Zone", zone, 260);
        }

        private void updateDayRange() {
            final int selectedYear = year.getValue();
            final int selectedMonth = month.getValue();
            final int lastDay = YearMonth.of(selectedYear, selectedMonth).lengthOfMonth();
            day.setRange(1, lastDay);
        }

        private void addChoice(String label, JComponent selector, int width) {
            final JPanel choice = new JPanel(new BorderLayout(0, 2));
            final JLabel title = new JLabel(label);
            title.setFont(title.getFont().deriveFont(10f));
            choice.add(title, BorderLayout.NORTH);
            if (selector instanceof ClampedNumberField) {
                JPanel numberField = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                numberField.add(selector);
                choice.add(numberField, BorderLayout.CENTER);
            } else {
                selector.setPreferredSize(new Dimension(width, selector.getPreferredSize().height));
                choice.add(selector, BorderLayout.CENTER);
            }
            if (getComponentCount() > 0) {
                add(Box.createRigidArea(new Dimension(8, 0)));
            }
            add(choice);
        }

        private ZonedDateTime getDateTime() {
            updateDayRange();
            final LocalDate date = LocalDate.of(
                    year.getValue(), month.getValue(), day.getValue());
            final LocalDateTime dateTime = date.atTime(
                    hour.getValue(), minute.getValue(), second.getValue());
            return dateTime.atZone((ZoneId) zone.getSelectedItem());
        }
    }

    private static final class ClampedNumberField extends JTextField {
        private int minimum;
        private int maximum;

        private ClampedNumberField(int initialValue, int minimum, int maximum, int columns) {
            super(columns);
            this.minimum = minimum;
            this.maximum = maximum;
            setHorizontalAlignment(JTextField.RIGHT);
            setText(Integer.toString(initialValue));
            ((AbstractDocument) getDocument()).setDocumentFilter(new DigitsOnlyFilter());
            addActionListener(event -> clampValue());
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent event) {
                    final java.awt.event.FocusEvent.Cause cause = event.getCause();
                    if (cause == java.awt.event.FocusEvent.Cause.TRAVERSAL_FORWARD
                            || cause == java.awt.event.FocusEvent.Cause.TRAVERSAL_BACKWARD) {
                        selectAll();
                    }
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    clampValue();
                }
            });
        }

        private int getValue() {
            return clampValue();
        }

        private void setValue(int value) {
            setText(Integer.toString(Math.max(minimum, Math.min(maximum, value))));
        }

        private void setRange(int minimum, int maximum) {
            this.minimum = minimum;
            this.maximum = maximum;
            clampValue();
        }

        private int clampValue() {
            final String entered = getText().trim();
            final int value;
            if (entered.isEmpty()) {
                value = minimum;
            }
            else {
                try {
                    value = (int) Math.max(minimum, Math.min(maximum, Long.parseLong(entered)));
                }
                catch (NumberFormatException exception) {
                    return setClampedText(maximum);
                }
            }
            return setClampedText(value);
        }

        private int setClampedText(int value) {
            setText(Integer.toString(value));
            return value;
        }
    }

    private static final class DigitsOnlyFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass bypass, int offset, String text, AttributeSet attributes)
                throws BadLocationException {
            if (text == null || text.matches("\\d*")) {
                super.insertString(bypass, offset, text, attributes);
            }
        }

        @Override
        public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet attributes)
                throws BadLocationException {
            if (text == null || text.matches("\\d*")) {
                super.replace(bypass, offset, length, text, attributes);
            }
        }
    }

    private static String formatZoneWithOffset(ZoneId zoneId) {
            final String offsetId = zoneId.getRules().getOffset(Instant.now()).getId();
            final String utcOffset = "Z".equals(offsetId)
                    ? "UTC+00:00"
                    : "UTC" + offsetId;
            return zoneId.getId() + " (" + utcOffset + ")";
        }
}
