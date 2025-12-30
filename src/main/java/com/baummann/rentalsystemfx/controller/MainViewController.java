package com.baummann.rentalsystemfx.controller;

import com.baummann.rentalsystemfx.data.test.DbContext;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainViewController {

    private DbContext dbContext;
    private Stage stage;

    public void setDbContext(DbContext dbContext) {
        this.dbContext = dbContext;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML private void handleMembers(ActionEvent event) {
        loadView(event, "/com/baummann/rentalsystemfx/members-view.fxml", "Members");
    }

    @FXML
    private void handleItems(ActionEvent event) {
        loadView(event, "/com/baummann/rentalsystemfx/items-view.fxml", "Items");
    }

    @FXML
    private void handleRentals(ActionEvent event) {
        loadView(event, "/com/baummann/rentalsystemfx/rentals-view.fxml", "Rentals");
    }

    @FXML
    public void handleEconomics(ActionEvent event) {
        loadView(event, "/com/baummann/rentalsystemfx/economics-view.fxml",  "Economics");
    }

    @FXML
    private void handleExit(ActionEvent event) {
        Platform.exit();
    }

    private void loadView(ActionEvent event, String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();

            if (controller instanceof NavigationController navController) {
                navController.setDbContext(dbContext);
                navController.setStage(stage);
            }

            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
