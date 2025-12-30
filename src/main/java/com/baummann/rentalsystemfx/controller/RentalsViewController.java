package com.baummann.rentalsystemfx.controller;

import com.baummann.rentalsystemfx.data.test.DbContext;
import com.baummann.rentalsystemfx.model.Item;
import com.baummann.rentalsystemfx.model.Member;
import com.baummann.rentalsystemfx.model.Rental;
import com.baummann.rentalsystemfx.service.ItemService;
import com.baummann.rentalsystemfx.service.MembershipService;
import com.baummann.rentalsystemfx.service.RentalService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Controller for rentals view, that communicates with RentalService and the UI.
public class RentalsViewController implements NavigationController {

    public Button bookButton;
    public Button showHistoryButton;
    @FXML private TableView<Item> itemsTable;
    @FXML private TableColumn<Item, Number> idColumn;
    @FXML private TableColumn<Item, String> nameColumn;
    @FXML private TableColumn<Item, String> typeColumn;
    @FXML private TableColumn<Item, Number> priceColumn;
    @FXML private TableColumn<Item, String> statusColumn;
    @FXML private TableColumn<Item, String> unavailableUntilColumn;

    @FXML private TextField memberIdField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField historyMemberIdField;
    @FXML private TextArea historyTextArea;

    // Injects all services and loads the table
    private DbContext dbContext;
    private RentalService rentalService;
    private MembershipService membershipService;
    private ItemService itemService;
    private Stage stage;

    private final ObservableList<Item> itemsData = FXCollections.observableArrayList();

    @Override
    public void setDbContext(DbContext dbContext) {
        this.dbContext = dbContext;
        this.rentalService = dbContext.getRentalService();
        this.membershipService = dbContext.getMembershipService();
        this.itemService = dbContext.getItemService();
        refreshItemsData();
    }

    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));
        nameColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        typeColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getClass().getSimpleName()));
        priceColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()));
        statusColumn.setCellValueFactory(c -> {
            Item item = c.getValue();
            return new SimpleStringProperty(
                    item.isRented() ? "Uthyrd" : "Tillgänglig"
            );
        });

        unavailableUntilColumn.setCellValueFactory(c -> {
            Item item = c.getValue();

            return rentalService.getUnavailableUntil(item)
                    .map(LocalDate::toString)
                    .map(SimpleStringProperty::new)
                    .orElse(new SimpleStringProperty("-"));
        });

        itemsTable.setItems(itemsData);
    }

    // Booking
    @FXML
    public void handleBookRental() {
        try {
            int memberId = Integer.parseInt(memberIdField.getText());
            Optional<Member> member = membershipService.findMemberById(memberId);
            Item item = itemsTable.getSelectionModel().getSelectedItem();
            LocalDate start = startDatePicker.getValue();
            LocalDate end = endDatePicker.getValue();

            if (member.isEmpty() || item == null || start == null || end == null) {
                showAlert("Fel", "Välj medlemsnummer, artikel samt start- och slutdatum.");
                return;
            }

            if (!item.isAvailable()) {
                showAlert("Fel", "Den valda artikeln är redan uthyrd.");
                refreshItemsData();
                return;
            }

            rentalService.rentItem(member.orElse(null), item.getId(), start, end);
            refreshItemsData();

        } catch (NumberFormatException e) {
            showAlert("Fel", "Ange ett giltigt medlemsnummer (ID).");
        }
    }

    @FXML
    public void handleReturnItem() {
        Item selectedItem = itemsTable.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            showAlert("Fel", "Välj en artikel att returnera.");
            return;
        }

        if (selectedItem.isAvailable()) {
            showAlert("Fel", "Den valda artikeln är inte uthyrd.");
            return;
        }

        try {
            rentalService.returnItem(selectedItem.getId());
            refreshItemsData();
            showAlert("Klar", "Artikeln har returnerats.");
        } catch (IllegalStateException e) {
            showAlert("Fel", e.getMessage());
        }
    }

    // Show rental history
    @FXML
    public void handleShowHistory() {
        try {
            int memberId = Integer.parseInt(historyMemberIdField.getText());
            Optional<Member> member = membershipService.findMemberById(memberId);

            if (member.isEmpty()) {
                historyTextArea.setText("Ingen medlem hittades med ID: " + memberId);
                return;
            }

            List<Rental> history = member.get().getRentalHistory();
            if (history.isEmpty()) {
                historyTextArea.setText("Inga tidigare uthyrningar för " + member.get().getName());
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Uthyrningshistorik för ").append(member.get().getName()).append(":\n");
            for (Rental r : history) sb.append(r).append("\n");

            historyTextArea.setText(sb.toString());

        } catch (NumberFormatException e) {
            showAlert("Fel", "Ange ett giltigt medlemsnummer (ID).");
        }
    }

    private void refreshItemsData() {
        itemsData.setAll(itemService.listItems());
    }

    // UI-feedback
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    //Navigation
    @FXML
    public void handleBackToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/baummann/rentalsystemfx/main-view.fxml"));
            Parent root = loader.load();

            MainViewController controller = loader.getController();
            controller.setDbContext(dbContext);
            controller.setStage(stage);

            stage.setScene(new Scene(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
