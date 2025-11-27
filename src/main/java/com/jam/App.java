package com.jam;

import java.io.IOException;

import com.jam.backend.Service.ContinuityService;
import com.jam.backend.Service.NoteService;
import com.jam.backend.Service.TagService;
import com.jam.backend.Service.UniverseService;
import com.jam.backend.Util.DatabaseUtil;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static BorderPane root;
    private static NoteService noteService;
    private static TagService tagService;
    private static UniverseService universeService;
    private static ContinuityService continuityService;

    static ContinuityService continuityService() {
        return continuityService;
    }
    static NoteService noteService() {
        return noteService;
    }
    static UniverseService universeService() {
        return universeService();
    }
    static TagService tagService() {
        return tagService;
    }


    private MenuBar buildMenuBar(Stage stage) {
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");
        Menu universesMenu = new Menu("Continuities");
        Menu browseTagsMenu = new Menu("Browse Tags");
        Menu settingsMenu = new Menu("Settings");
        Menu helpMenu = new Menu("Help");

        MenuItem homeItem = new MenuItem("Home");
        MenuItem backUp = new MenuItem("Back up Field Notes");
        MenuItem sync = new MenuItem("Sync Field Notes");
        SeparatorMenuItem s1 = new SeparatorMenuItem();
        MenuItem exitItem = new MenuItem("Exit...");
        fileMenu.getItems().addAll(homeItem, backUp, sync, s1, exitItem);

        MenuItem createNewUniverse = new MenuItem("Create new Universe...");
        MenuItem changeCurrentUniverse = new MenuItem("Change current Universe");
        SeparatorMenuItem s2 = new SeparatorMenuItem();
        MenuItem createNewContinuity = new MenuItem("Create new Continuity");
        MenuItem changeCurrentContinuity = new MenuItem("Change current Continuity...");
        universesMenu.getItems().addAll(changeCurrentUniverse, changeCurrentContinuity, s2, createNewUniverse, createNewContinuity);

        Menu charactersMenu = new Menu("Characters");
        Menu objectsMenu = new Menu("Objects");
        Menu loreMenu = new Menu("Lore");
        SeparatorMenuItem s3 = new SeparatorMenuItem();
        MenuItem seeAllTags = new MenuItem("See all Tags...");
        SeparatorMenuItem s4 = new SeparatorMenuItem();
        MenuItem createNewCategory = new MenuItem("Create new Tag Category...");
        MenuItem manageCategories = new MenuItem("Manage tags");
        browseTagsMenu.getItems().addAll(charactersMenu, objectsMenu, loreMenu, s3, seeAllTags, s4, createNewCategory, manageCategories);
        
        MenuItem protagonistsItem = new MenuItem("Protagonists");
        MenuItem AntagonistsItem = new MenuItem("Antagonists");
        MenuItem supportingCasts = new MenuItem("Supporting Cast Members");
        SeparatorMenuItem s5 = new SeparatorMenuItem();
        MenuItem seeAllCharacters = new MenuItem("See all Characters...");
        SeparatorMenuItem s6 = new SeparatorMenuItem();
        MenuItem createNewCharacterType = new MenuItem("Create new Character type...");
        charactersMenu.getItems().addAll(protagonistsItem, AntagonistsItem, supportingCasts, s5, seeAllCharacters, s6, createNewCharacterType);

        MenuItem magicalObjectsItem = new MenuItem("Magical Objects");
        MenuItem technologicalObjectsItem = new MenuItem("Technological Objects");
        MenuItem dangerousObjectsItem = new MenuItem("Dangerous Items");
        SeparatorMenuItem s7 = new SeparatorMenuItem();
        MenuItem seeAllObjects = new MenuItem("See all Objects...");
        SeparatorMenuItem s8 = new SeparatorMenuItem();
        MenuItem createNewObjectType = new MenuItem("Create new Object type...");
        objectsMenu.getItems().addAll(magicalObjectsItem, technologicalObjectsItem, dangerousObjectsItem, s7, seeAllObjects, s8, createNewObjectType);

        Menu geographyMenu = new Menu("Geography");
        MenuItem religionsItem = new MenuItem("Religions");
        MenuItem magicItem = new MenuItem("Magic");
        MenuItem scienceItem = new MenuItem("Science");
        SeparatorMenuItem s9 = new SeparatorMenuItem();
        MenuItem seeAllLore = new MenuItem("See all Lore...");
        SeparatorMenuItem s10 = new SeparatorMenuItem();
        MenuItem createNewLoreType = new MenuItem("Create new Lore type...");
        loreMenu.getItems().addAll(geographyMenu, religionsItem, magicItem, scienceItem, s9, seeAllLore, s10, createNewLoreType);

        MenuItem citiesItem = new MenuItem("Cities/Towns");
        MenuItem countriesItem = new MenuItem("Countries");
        MenuItem planetsItem = new MenuItem("Planets");
        geographyMenu.getItems().addAll(citiesItem, countriesItem, planetsItem);

        MenuItem personalInfo = new MenuItem("Personal information");
        MenuItem layoutSettings = new MenuItem("Customize layout");
        settingsMenu.getItems().addAll(personalInfo, layoutSettings);

        MenuItem faqItem = new MenuItem("FAQ");
        MenuItem reportBug = new MenuItem("Report bug");
        helpMenu.getItems().addAll(faqItem, reportBug);

        menuBar.getMenus().addAll(fileMenu, universesMenu, browseTagsMenu, settingsMenu, helpMenu);

        exitItem.setOnAction(event -> stage.close());

        return menuBar;
    }

    @Override
    public void start(Stage stage) throws IOException {
        

        /*
        Stage       the main application window
        Scene       what's displayed INSIDE that window
                    (root of GUI component tree)
        Parent      root layout node for my scene
                    (created by loadFXML)
                    i.e. top-level UI layout element
        loadFXML()  loads the primary.fxml file (my layout)
                    a Scene is created using that layout
        setScene()  scene then attached to window
        stage.show  window displayed
        */
        noteService = new NoteService();
        tagService = new TagService();
        universeService = new UniverseService();
        continuityService = new ContinuityService();

        MenuBar menuBar = buildMenuBar(stage);
        root = new BorderPane();
        root.setTop(menuBar);

        Parent content = loadFXML("primary");
        root.setCenter(content);

        scene = new Scene(root, 640, 480);
        stage.setTitle("StickPad Field Notes");
        stage.setScene(scene);
        stage.show();
    }

    /*
     * Convenience method that allows you to swap entire UI layout at
     * runtime
     * EXAMPLE USE CASE:
     *      have login and dashboard layout
     *      after login, call:
     *          App.setRoot("dashboard");
     *      this replaces UI without opening a new Window (handy!)
     */
    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    static void setCenter(String fxml) {
        try {
            Parent newContent = loadFXML(fxml);
            root.setCenter(newContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void setCenter(Parent newContent) {
        root.setCenter(newContent);
    }

    static void setBottom(String fxml) {
        try {
            Parent newContent = loadFXML(fxml);
            root.setBottom(newContent);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void setBottom(Parent newContent) {
        root.setBottom(newContent);
    }

    private static Parent loadFXML(String fxml) throws IOException {
        /*
         *  an FXML is an .xml file for defining UIs like so:
         *  <AnchorPane xmlns:fx="http://javafx.com/fxml" fx:controller="com.example.app.PrimaryController">
                <Button text="Click me!" onAction="#handleButtonClick" />
            </AnchorPane>
         */
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        DatabaseUtil db_util = new DatabaseUtil();
        /*
        running launch():
            (1) starts JavaFX runtime,
            (2) creates an instance of App class
            (3) calls start(Stage stage) method to build + show first window
        */
        try {
            db_util.createDatabase("./h2/database.db", "./h2/setup.txt");
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
        launch();
    }

}