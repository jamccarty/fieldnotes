package com.jam;

import java.io.IOException;
import java.util.ArrayList;

import com.jam.backend.Entities.Tag;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class SearchController {
    public static HBox searchBar = null;
    private static VBox possibleTagBox = new VBox(10);
    static ArrayList<Tag> searchingTags = null;
    static String searchSubstring = null;
    
    void showPossibleTags(ArrayList<Tag> tags) {
        possibleTagBox.getChildren().clear();
        for (Tag tag : tags) {
            Text tag_text = new Text(tag.getText());

            tag_text.setOnMouseClicked(event -> {
                SearchController.searchingTags.add(tag);
                hidePossibleTags();
                // Add your desired logic here
            });

            tag_text.setOnMouseEntered(event -> tag_text.setFill(Color.ALICEBLUE));
            tag_text.setOnMouseExited(event -> tag_text.setFill(Color.WHITE));

            possibleTagBox.getChildren().add(tag_text);
        }
        possibleTagBox.setVisible(true);
    }

    void hidePossibleTags() {
        possibleTagBox.getChildren().clear();
        possibleTagBox.setVisible(false);
    }

    private void setupSearchBar() {
        TextField noteSearchInput = new TextField();
        TextField tagSearchInput = new TextField();

        tagSearchInput.textProperty().addListener((observable, oldValue, newValue) -> {
            ArrayList<Tag> possible_tags = App.tagService().searchBySubstring(newValue);
            //todo display it somehow
            showPossibleTags(possible_tags);
        });

        VBox tagSearchBox = new VBox(tagSearchInput, possibleTagBox);

        VBox searchTextFields = new VBox(noteSearchInput, tagSearchBox);

        Button searchButton = new Button("Search");
        searchButton.textProperty().addListener((event) -> {
            hidePossibleTags();
            search();
        });
        searchBar = new HBox(searchTextFields, searchButton);
    }

    HBox getSearchBar() {
        if (searchBar == null) {
            setupSearchBar();
        }
        return searchBar;
    }

    void search() {
        App.setCenter("secondary");
        searchingTags = new ArrayList<>();
        /*
         * @ FXML means on action -- this is basically handling button clicks
         * so that when you click a button, you'll swap scenes
         */
    }

    @FXML
    void setSecondary() throws IOException {
        App.setCenter("secondary");
        /*
         * @ FXML means on action -- this is basically handling button clicks
         * so that when you click a button, you'll swap scenes
         */
    }
}
