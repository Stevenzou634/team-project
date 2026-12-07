package view.search_dialog;

import interface_adapter.body_code_search.SearchController;
import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SmallBodySearchViewModel;
import use_case.body_code_search.BodySearchStrategy;
import use_case.body_code_search.SearchInputData;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/** View for constructing and submitting small-body filter searches. */
public class SmallBodySearchView extends JPanel implements BodySearchStrategy {
	private final JPanel filterRows = new JPanel();
	private final List<FilterRow> rows = new ArrayList<>();
	private final JButton addFilterButton = new JButton("Add filter");
	private final JButton searchButton = new JButton("Search");
	private final JLabel validationMessage = new JLabel(" ");
	private SearchController searchController;

	/** Creates the small-body search form with its initial filter row. */
	public SmallBodySearchView() {
		this.setLayout(new BorderLayout(8, 8));

		JLabel title = new JLabel("Search small bodies");
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		title.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

		filterRows.setLayout(new BoxLayout(filterRows, BoxLayout.Y_AXIS));
		JScrollPane filterScrollPane = new JScrollPane(filterRows);
		filterScrollPane.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

		validationMessage.setForeground(new Color(170, 35, 35));
		validationMessage.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
		actions.add(addFilterButton);
		actions.add(searchButton);

		JPanel footer = new JPanel(new BorderLayout());
		footer.add(validationMessage, BorderLayout.CENTER);
		footer.add(actions, BorderLayout.SOUTH);

		this.add(title, BorderLayout.NORTH);
		this.add(filterScrollPane, BorderLayout.CENTER);
		this.add(footer, BorderLayout.SOUTH);

		addFilterButton.addActionListener(event -> addFilterRow());
		searchButton.addActionListener(event -> submitSearch());
		addFilterRow();
	}

	/** Supplies the controller used to submit validated filter requests. */
	public void setSearchController(SearchController searchController) {
		this.searchController = searchController;
	}

	private void addFilterRow() {
		FilterRow row = new FilterRow();
		rows.add(row);
		filterRows.add(row);
		refreshRemoveButtons();
		filterRows.revalidate();
		filterRows.repaint();
	}

	private void removeFilterRow(FilterRow row) {
		if (rows.size() <= 1) {
			return;
		}
		rows.remove(row);
		filterRows.remove(row);
		refreshRemoveButtons();
		filterRows.revalidate();
		filterRows.repaint();
	}

	private void refreshRemoveButtons() {
		boolean canRemove = rows.size() > 1;
		for (FilterRow row : rows) {
			row.removeButton.setEnabled(canRemove);
		}
	}

	public SearchState.SearchModes getSearchMode() {
		return SearchState.SearchModes.SMALL_BODY;
	}

	public String getViewName() {
		return SmallBodySearchViewModel.VIEW_NAME;
	}

	@Override
	public Optional<SearchInputData> buildInputData() {
		validationMessage.setText(" ");
		SearchInputData.SearchInputDataBuilder builder = new SearchInputData.SearchInputDataBuilder(false);
		boolean valid = true;

		for (FilterRow row : rows) {
			SearchInputData.Filter filter = row.readFilter();
			if (filter == null) {
				valid = false;
			} else {
				builder.addFilter(filter.parameter(), filter.comparisonType(), filter.value());
			}
		}

		if (!valid) {
			validationMessage.setText("Enter a non-negative finite number for each highlighted filter.");
			return Optional.empty();
		}
		return Optional.of(builder.build());
	}

	private void submitSearch() {
		Optional<SearchInputData> inputData = buildInputData();
		if (inputData.isEmpty()) {
			return;
		}
		if (searchController == null) {
			throw new IllegalStateException("SearchController has not been set");
		}

		searchButton.setEnabled(false);
		validationMessage.setText("Searching...");
		new SwingWorker<Void, Void>() {
			@Override
			protected Void doInBackground() {
				searchController.execute(inputData.get());
				return null;
			}

			@Override
			protected void done() {
				searchButton.setEnabled(true);
				try {
					get();
					validationMessage.setText("Search request completed.");
				} catch (InterruptedException exception) {
					Thread.currentThread().interrupt();
					validationMessage.setText("Search request failed.");
				} catch (ExecutionException exception) {
					validationMessage.setText("Search request failed.");
				}
			}
		}.execute();
	}

	private final class FilterRow extends JPanel {
		private final JComboBox<SearchInputData.FilterParameter> parameterSelector =
				new JComboBox<>(SearchInputData.FilterParameter.values());
		private final JTextField valueField = new JTextField(8);
		private final JButton removeButton = new JButton("Remove");
		private final Border originalValueBorder = valueField.getBorder();
		private final EnumMap<SearchInputData.ComparisonTypes, JToggleButton> comparisonButtons =
				new EnumMap<>(SearchInputData.ComparisonTypes.class);

		private FilterRow() {
			this.setLayout(new BorderLayout(5, 0));
			parameterSelector.setRenderer(new DefaultListCellRenderer() {
				@Override
				public Component getListCellRendererComponent(JList<?> list, Object value, int index,
						boolean isSelected, boolean cellHasFocus) {
					String label = value instanceof SearchInputData.FilterParameter parameter
							? parameterLabel(parameter) : "";
					return super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
				}
			});

			ButtonGroup comparisonGroup = new ButtonGroup();
			for (SearchInputData.ComparisonTypes comparisonType : SearchInputData.ComparisonTypes.values()) {
				JToggleButton button = new JToggleButton(comparisonSymbol(comparisonType));
				button.setToolTipText(comparisonType.name().replace('_', ' '));
				comparisonGroup.add(button);
				comparisonButtons.put(comparisonType, button);
			}
			comparisonButtons.get(SearchInputData.ComparisonTypes.EQUAL).setSelected(true);

			parameterSelector.setToolTipText("Filter parameter");
			valueField.setToolTipText("Numeric value");
			removeButton.addActionListener(event -> removeFilterRow(this));

			JPanel leadingControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
			leadingControls.add(parameterSelector);
			for (JToggleButton button : comparisonButtons.values()) {
				leadingControls.add(button);
			}
			this.add(leadingControls, BorderLayout.WEST);
			this.add(valueField, BorderLayout.CENTER);
			this.add(removeButton, BorderLayout.EAST);

			int controlHeight = Math.max(parameterSelector.getPreferredSize().height,
					removeButton.getPreferredSize().height);
				Dimension preferredFieldSize = valueField.getPreferredSize();
				valueField.setPreferredSize(new Dimension(preferredFieldSize.width, controlHeight));
				valueField.setMinimumSize(new Dimension(0, controlHeight));
				valueField.setMaximumSize(new Dimension(Integer.MAX_VALUE, controlHeight));
			Dimension preferredRowSize = getPreferredSize();
			setMaximumSize(new Dimension(Integer.MAX_VALUE, preferredRowSize.height));
		}

		private SearchInputData.Filter readFilter() {
			try {
				float value = Float.parseFloat(valueField.getText().trim());
				SearchInputData.FilterParameter parameter =
						(SearchInputData.FilterParameter) parameterSelector.getSelectedItem();
				SearchInputData.ComparisonTypes comparisonType = comparisonButtons.entrySet().stream()
						.filter(entry -> entry.getValue().isSelected())
						.map(java.util.Map.Entry::getKey)
						.findFirst()
						.orElse(SearchInputData.ComparisonTypes.EQUAL);
				SearchInputData.Filter filter = new SearchInputData.Filter(parameter, comparisonType, value);
				valueField.setBorder(originalValueBorder);
				valueField.setToolTipText("Numeric value");
				return filter;
			} catch (IllegalArgumentException exception) {
				valueField.setBorder(BorderFactory.createLineBorder(new Color(170, 35, 35)));
				valueField.setToolTipText("Please enter a positive finite number");
				return null;
			}
		}
	}

	/** Returns the user-facing label for a filter parameter. */
	private static String parameterLabel(SearchInputData.FilterParameter parameter) {
		return switch (parameter) {
			case SEMI_MAJOR_AXIS -> "Semi-major axis";
			case ECCENTRICITY -> "Eccentricity";
			case INCLINATION -> "Inclination";
			case PERIHELION_DISTANCE -> "Perihelion distance";
			case APHELION_DISTANCE -> "Aphelion distance";
			case ORBITAL_PERIOD -> "Orbital period";
		};
	}

	/** Returns the display symbol for a comparison choice. */
	private static String comparisonSymbol(SearchInputData.ComparisonTypes comparisonType) {
		return switch (comparisonType) {
			case LESS_THAN -> "<";
			case GREATER_THAN -> ">";
			case NOT_EQUAL -> "<>";
			case EQUAL -> "=";
		};
	}
}
