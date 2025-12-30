package com.baummann.rentalsystemfx.controller;

import com.baummann.rentalsystemfx.data.test.DbContext;
import javafx.stage.Stage;

// Interface that is implemented by the other controllers for easier navigation
public interface NavigationController {
    void setDbContext(DbContext dbContext);
    void setStage(Stage stage);
}
