package com.jam;

import java.io.IOException;

import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setCenter("secondary");
        /*
         * @ FXML means on action -- this is basically handling button clicks
         * so that when you click a button, you'll swap scenes
         */
    }
}
