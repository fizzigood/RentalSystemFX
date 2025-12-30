package com.baummann.rentalsystemfx.controller;

import com.baummann.rentalsystemfx.data.test.DbContext;
import com.baummann.rentalsystemfx.model.Member;
import com.baummann.rentalsystemfx.service.MembershipService;
import com.baummann.rentalsystemfx.service.pricing.Premium;
import com.baummann.rentalsystemfx.service.pricing.PricePolicy;
import com.baummann.rentalsystemfx.service.pricing.Standard;
import com.baummann.rentalsystemfx.service.pricing.Student;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;

// Controlls members view
public class MembersViewController implements NavigationController {

    // FXML components
    @FXML private TableView<Member> membersTable;
    @FXML private TableColumn<Member, Integer> idColumn;
    @FXML private TableColumn<Member, String> nameColumn;
    @FXML private TableColumn<Member, String> policyColumn;

    @FXML private TextField searchField;
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private ComboBox<PricePolicy> policyComboBox;

    // Data and services
    private DbContext dbContext;
    private MembershipService membershipService;
    private Stage stage;
    private final ObservableList<Member> membersData = FXCollections.observableArrayList();

    @Override
    public void setDbContext(DbContext dbContext) {
        this.dbContext = dbContext;
        this.membershipService = dbContext.getMembershipService();
        membersTable.setItems(membersData);
    }

    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    // Initialize
    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(cell -> {
            Member m = cell.getValue();
            return new SimpleIntegerProperty(m == null ? 0 : m.getId()).asObject();
        });

        nameColumn.setCellValueFactory(cell -> {
            Member m = cell.getValue();
            return new SimpleStringProperty(m == null ? "" : m.getName());
        });

        policyColumn.setCellValueFactory(cell -> {
            Member m = cell.getValue();
            return new SimpleStringProperty(
                    m == null ? "" : m.getPolicy().getClass().getSimpleName()
            );
        });

        membersTable.setItems(membersData);

        // Combobox for Price Policy
        policyComboBox.getItems().setAll(
                new Premium(),
                new Standard(),
                new Student()
        );

        // Only class name visible in combobox
        policyComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(PricePolicy policy) {
                if (policy == null) return "";
                return policy.getClass().getSimpleName();
            }

            @Override
            public PricePolicy fromString(String string) {
                return null;
            }
        });

    }

    // Find member by ID
    @FXML
    public void handleSearch() {
        try {
            int id = Integer.parseInt(searchField.getText());

            membershipService.findMemberById(id)
                    .ifPresentOrElse(
                            member -> membersData.setAll(member),
                            membersData::clear
                    );
        } catch (NumberFormatException e) {
            membersData.clear();
        }
    }

    // Show all
    @FXML
    public void handleShowAll() {
        membersData.setAll(membershipService.listMembers());
    }

    // Add member
    @FXML
    public void handleAddMember() {
        int id = Integer.parseInt(idField.getText());
        String name = nameField.getText();
        PricePolicy policy = policyComboBox.getValue();

        membershipService.addMember(id, name, policy)
                .ifPresent(membersData::add);
    }

    // Update Price Policy
    @FXML
    public void handleChangePolicy() {
        Member selected =
                membersTable.getSelectionModel().getSelectedItem();
        PricePolicy policy = policyComboBox.getValue();

        if (selected == null || policy == null) return;

        membershipService.changeMemberPolicy(selected.getId(), policy);
        membersTable.refresh();
    }

    // Delete member
    @FXML
    public void handleRemoveMember() {
        Member selected = membersTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return; // Ingen vald medlem
        }

        boolean removed = membershipService.removeMember(selected.getId());

        if (removed) {
            membersData.remove(selected);
        }
    }

    @FXML
    public void handleBackToMain()  throws IOException {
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
}
