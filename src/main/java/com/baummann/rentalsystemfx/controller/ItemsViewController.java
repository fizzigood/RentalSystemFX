package com.baummann.rentalsystemfx.controller;

import com.baummann.rentalsystemfx.data.test.DbContext;
import com.baummann.rentalsystemfx.model.Item;
import com.baummann.rentalsystemfx.service.ItemService;
import com.baummann.rentalsystemfx.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

// Controller for items view, that communicates with ItemService and the UI.
public class ItemsViewController implements NavigationController {

    // FXML components that connects to the components in the FXML-file
    @FXML private TableView<Item> itemsTable;
    @FXML private TableColumn<Item, Integer> idColumn;
    @FXML private TableColumn<Item, String> nameColumn;
    @FXML private TableColumn<Item, Number> priceColumn;
    @FXML private TableColumn<Item, String> typeColumn;

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField brandField;

    @FXML private ComboBox<String> typeComboBox;

    private DbContext dbContext; // Mockup database
    private ItemService itemService;
    private Stage stage;
    private final ObservableList<Item> itemsData = FXCollections.observableArrayList(); // To sort through data

    @Override
    public void setDbContext(DbContext dbContext) {
        this.dbContext = dbContext;
        this.itemService = dbContext.getItemService();
        itemsData.setAll(itemService.listItems()); // Gets all items from service and adds them to list
        itemsTable.setItems(itemsData); // Connects the list to the table
    }

    // setStage is used change views
    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void initialize() {

        // Connects id-column to Item.getid()
        idColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(
                        c.getValue().getId()
                ).asObject()
        );
        // Show name
        nameColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getName()
                )
        );
        // Shows type of item by showing class-name
        typeColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getClass().getSimpleName()
                )
        );
        // Shows daily rental cost
        priceColumn.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(
                        c.getValue().getPrice()
                )
        );

        typeComboBox.getItems().addAll("Instrument", "Equipment"); // Puts the items in the combobox
        typeComboBox.getSelectionModel().selectFirst();

        itemsTable.setItems(itemsData); // Tells the table to use the observable list
    }

    // Find item with id and show only the one found in table
    @FXML
    public void handleSearch() {
            int id = Integer.parseInt(idField.getText());

            itemService.findItemById(id).ifPresent(itemsData::setAll);
    }

    // Show all items
    @FXML
    public void handleShowAll() {
        itemsData.setAll(itemService.listItems());
    }

    // Add an item with user input.
    @FXML
    public void handleAddItem() {

        int id = Integer.parseInt(idField.getText());
        String name = nameField.getText();
        double price = Double.parseDouble(priceField.getText());
        String type = typeComboBox.getValue();

        Item item;

        if ("Instrument".equals(type)) {
            String brand = brandField.getText();
            item = new Instrument(id, name, brand, price);
            itemService.addInstrument(id, name, brand, price);
        } else {
            item = new Equipment(id, name, price);
            itemService.addEquipment(id, name, price);
        }
        itemsData.add(item);
        clearFields();
    }


    // Delete the selected item
    @FXML
    public void handleDeleteItem() {
        Item selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        boolean removed = itemService.removeItem(selected.getId());
        if (removed) {
            itemsData.remove(selected);
        }
    }

    // Navigate back to main menu
    @FXML
    public void handleBackToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/baummann/rentalsystemfx/main-view.fxml")
            );
            Parent root = loader.load();

            MainViewController controller = loader.getController();
            controller.setDbContext(dbContext);
            controller.setStage(stage);

            stage.setScene(new javafx.scene.Scene(root));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void clearFields() {
        idField.clear();
        nameField.clear();
        priceField.clear();
        brandField.clear();
    }
}
