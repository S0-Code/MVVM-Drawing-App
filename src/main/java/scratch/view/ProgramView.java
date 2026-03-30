package scratch.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import scratch.model.*;
import scratch.viewmodel.MainViewModel;
import javafx.scene.paint.Color;

public class ProgramView extends VBox {
    private final ListView<Action> choosenActions = new ListView<>();
    private final Label choosenActionsTitle = new Label("Programme");

    private final Button duplicateButton = new Button("Dupliquer"),
            removeButton = new Button("Supprimer"),
            upButton = new Button("Monter"),
            downButton = new Button("Descendre"),
            clearButton = new Button("Vider tout");

    private final TitledPane detailPane = new TitledPane();
    private final TextField actionValue = new TextField("");
    private final Label errValue = new Label("");
    private final HBox buttonBoxMiddle = new HBox(10);

    private final MainViewModel mainViewModel;

    public ProgramView(MainViewModel mainViewModel) {
        super(10);
        this.mainViewModel = mainViewModel;
        this.setPadding(new Insets(16, 16, 12, 16));

        configMiddle();
        loadData();
        configActions();
        configButtonsDisabling();
        configSelectionModels();
    }

    private void configMiddle() {
        buttonBoxMiddle.getChildren().addAll(upButton, downButton, duplicateButton, removeButton, clearButton);

        detailPane.setText("Détail de l'action");
        detailPane.setCollapsible(false);
        detailPane.setPrefHeight(130);

        Label defaultLabel = new Label("(aucune action sélectionnée)");
        detailPane.setContent(defaultLabel);

        configErrorLabel();

        this.getChildren().addAll(
                choosenActionsTitle,
                choosenActions,
                buttonBoxMiddle,
                detailPane
        );
    }

    private void configErrorLabel() {
        errValue.setVisible(false);
        errValue.setManaged(false);
        errValue.setTextFill(Color.INDIANRED);

        errValue.visibleProperty().bind(mainViewModel.currentValueValidProperty().not());
        errValue.managedProperty().bind(errValue.visibleProperty());
        errValue.textProperty().bind(mainViewModel.errorTextProperty());
    }

    private void loadData() {
        choosenActions.setItems(mainViewModel.getChoosenActions());
        // On passe 'true' car le programme doit afficher les valeurs
        choosenActions.setCellFactory(lv -> new ActionCell(true));
    }

    private void configActions() {
        removeButton.setOnAction(e -> mainViewModel.removeAction());
        upButton.setOnAction(e -> mainViewModel.upAction());
        downButton.setOnAction(e -> mainViewModel.downAction());
        clearButton.setOnAction(e -> mainViewModel.clearActions());
        duplicateButton.setOnAction(e -> mainViewModel.duplicateAction());

        actionValue.textProperty().addListener((obs, old, newVal) -> {
            int index = choosenActions.getSelectionModel().getSelectedIndex();

            String text = newVal.trim();
            VariableOrLitteral value = null;

            if (!text.isEmpty()) {
                if (text.matches("-?\\d+")) {
                    value = new Literal(Integer.parseInt(text));
                } else {
                    value = new Variable(text);
                }
            }

            mainViewModel.updateValue(index, value);
        });
    }

    private void configButtonsDisabling() {
        removeButton.disableProperty().bind(mainViewModel.canRemove().not());
        upButton.disableProperty().bind(mainViewModel.canUp().not());
        downButton.disableProperty().bind(mainViewModel.canDown().not());
        clearButton.disableProperty().bind(mainViewModel.canClear().not());
        duplicateButton.disableProperty().bind(mainViewModel.canDuplicate().not());
    }

    private void configSelectionModels() {
        this.choosenActions.getSelectionModel().selectedIndexProperty().addListener((observable, oldValue, newValue) -> {
            this.mainViewModel.choosenIndexProperty().setValue(newValue.intValue());
        });
        this.mainViewModel.choosenIndexProperty().addListener((observable, oldValue, newValue) -> {
            this.choosenActions.getSelectionModel().select(newValue.intValue());
        });
        this.mainViewModel.getCurrentIndexProperty().addListener((observable, oldValue, newValue) -> {
            this.choosenActions.getSelectionModel().select(newValue.intValue());
        });
        this.choosenActions.getSelectionModel().selectedItemProperty().addListener((obs, oldAction, newAction) -> {
            updateDetailPane(newAction);
        });
    }

    private void updateDetailPane(Action selectedAction){
        if (selectedAction == null) {
            detailPane.setContent(new Label("(aucune sélection)"));
        } else if (selectedAction.valueProperty() == null) {
            detailPane.setContent(new Label(selectedAction.displayName()));
        } else {
            HBox detailContent = new HBox(10);
            detailContent.setAlignment(Pos.CENTER_LEFT);

            Label actionLabel = new Label(selectedAction.displayName());
            actionValue.setText(String.valueOf(selectedAction.valueProperty().get()));
            actionValue.setPrefWidth(60);

            Label unitLabel = new Label();

            detailContent.getChildren().addAll(actionLabel, actionValue, unitLabel);
            detailPane.setContent(new VBox(5, detailContent, errValue));

            actionValue.requestFocus();
            actionValue.selectAll();
        }
    }
}