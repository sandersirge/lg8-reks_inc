package ee.ut.math.tvt.salessystem.ui.controllers;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.awt.*;
import java.net.URL;
import java.util.ResourceBundle;
public class TeamController implements Initializable {
    private final SalesSystemDAO dao;
    @FXML
    private Label name;

    @FXML
    private Label leader;

    @FXML
    private Label leaderEmail;
    @FXML
    private Label members;

    private Image image; // TODO: add image to application.properties
    private ResourceBundle bundle;

    public TeamController(SalesSystemDAO dao) {
        this.dao = dao;
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load application.properties file as a ResourceBundle
        bundle = ResourceBundle.getBundle("application");

        // Set the label text from properties file
        name.setText(bundle.getString("team.name"));
        leader.setText(bundle.getString("team.leader"));
        leaderEmail.setText(bundle.getString("team.leader.email"));
        members.setText(bundle.getString("team.members"));


    }
}
