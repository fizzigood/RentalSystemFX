package com.baummann.rentalsystemfx;

import com.baummann.rentalsystemfx.controller.MainViewController;
import com.baummann.rentalsystemfx.data.Inventory;
import com.baummann.rentalsystemfx.data.MemberRegistry;
import com.baummann.rentalsystemfx.data.test.DbContext;
import com.baummann.rentalsystemfx.data.test.TestDataLoader;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        DbContext dbContext = new DbContext();

        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);

        stage.setTitle("RentalSystemFX");

        MainViewController controller = fxmlLoader.getController();
        controller.setDbContext(dbContext);
        controller.setStage(stage);

        stage.setScene(scene);
        stage.show();
    }

}
