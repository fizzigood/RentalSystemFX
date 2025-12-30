package com.baummann.rentalsystemfx.controller;

import com.baummann.rentalsystemfx.data.test.DbContext;
import com.baummann.rentalsystemfx.service.MembershipService;
import com.baummann.rentalsystemfx.service.RentalService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class EconomicsViewController implements NavigationController {

    private DbContext dbContext;
    private RentalService rentalService;
    private MembershipService membershipService;
    private Stage stage;

    @FXML private Label totalRevenueLabel;
    @FXML private Label rentalRevenueLabel;
    @FXML private Label membershipRevenueLabel;

    @Override
    public void setDbContext(DbContext dbContext) {
        this.dbContext = dbContext;

        // hämta services från context
        this.rentalService = dbContext.getRentalService();
        this.membershipService = dbContext.getMembershipService();

        updateRevenueView();
    }

    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void updateRevenueView() {
        double rentalRevenue = rentalService.calculateRentalRevenue();
        double membershipRevenue = membershipService.calculateMembershipRevenue();
        double totalRevenue = rentalRevenue + membershipRevenue;

        totalRevenueLabel.setText(
                String.format("Totala intäkter: %.2f sek", totalRevenue)
        );
        rentalRevenueLabel.setText(
                String.format("Hyresintäkter: %.2f sek", rentalRevenue)
        );
        membershipRevenueLabel.setText(
                String.format("Medlemsavgifter: %.2f sek", membershipRevenue)
        );
    }

    // Navigation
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
