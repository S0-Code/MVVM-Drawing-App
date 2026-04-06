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

        detailPane.setContent(new Label("(aucune action sélectionnée)"));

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

    private void updateDetailPane(Action selectedAction) {
        if (selectedAction == null) {
            detailPane.setContent(new Label("(aucune sélection)"));
            return;
        }

        HBox detailContent = new HBox(10);
        detailContent.setAlignment(Pos.CENTER_LEFT);
        int index = choosenActions.getSelectionModel().getSelectedIndex();


        switch (selectedAction.getType()) {
            case VAR_DECLARATION:
                detailContent.getChildren().addAll(
                        new Label("Déclaration de la variable"),
                        createTargetNameField(selectedAction, index)
                );
                break;

            case VAR_ASSIGNMENT:
                Button btnPlus = new Button("+");
                Button btnMinus = new Button("-");
                detailContent.getChildren().addAll(
                        new Label("Assignation de la variable"),
                        createTargetNameField(selectedAction, index),
                        new Label("valeur :"),
                        createValueField(selectedAction, index),
                        btnPlus,
                        btnMinus
                );
                break;

            case INCREMENT_VARIABLE:
                detailContent.getChildren().addAll(
                        new Label("Incrémentation de la variable"),
                        createTargetNameField(selectedAction, index),
                        new Label("de"),
                        createValueField(selectedAction, index)
                );
                break;

            case MOVE_FORWARD:
            case TURN_LEFT:
            case TURN_RIGHT:
            case REPEAT:
                String baseName = selectedAction.displayName();
                if (baseName.contains(":")) {
                    baseName = baseName.split(":")[0].trim();
                } else if (baseName.contains(" de ")) {
                    baseName = baseName.substring(0, baseName.indexOf(" de ") + 3).trim();
                } else {
                    baseName = "Avancer de";
                }

                String unit = "pixels";
                if (selectedAction.getType() == Type.TURN_LEFT || selectedAction.getType() == Type.TURN_RIGHT) unit = "degrés";
                if (selectedAction.getType() == Type.REPEAT) unit = "fois";

                detailContent.getChildren().addAll(
                        new Label(baseName),
                        createValueField(selectedAction, index),
                        new Label(unit)
                );
                break;

            default: // PEN_UP, PEN_DOWN...
                detailContent.getChildren().add(new Label(selectedAction.displayName()));
                break;
        }

        detailPane.setContent(new VBox(5, detailContent, errValue));
    }

    // --- MÉTHODES UTILITAIRES POUR GÉNÉRER LES CHAMPS ---

    private TextField createTargetNameField(Action action, int index) {
        TextField nameField = new TextField();
        nameField.setPrefWidth(60);

        nameField.setText(action.valueProperty().get().getName());

        nameField.textProperty().addListener((obs, old, newVal) -> {
            mainViewModel.updateVariableName(index, newVal.trim());
        });

        return nameField;
    }

    private TextField createValueField(Action action, int index) {
        TextField valueField = new TextField();
        valueField.setPrefWidth(60);

        if (action.valueProperty() != null && action.valueProperty().get() != null) {
            valueField.setText(action.valueProperty().get().toString());
        }

        valueField.textProperty().addListener((obs, old, newVal) -> {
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

        javafx.application.Platform.runLater(() -> {
            valueField.requestFocus();
            valueField.selectAll();
        });

        return valueField;
    }
}