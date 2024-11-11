package ee.ut.math.tvt.salessystem.ui.controllers;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

//import javax.swing.text.html.ImageView;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TeamController implements Initializable {
    private final SalesSystemDAO dao;

    private static final Logger log = LogManager.getLogger(TeamController.class);
    @FXML
    private Label name;

    @FXML
    private Label leader;

    @FXML
    private Label leaderEmail;
    @FXML
    private Label members;

    @FXML
    private ImageView image;
    private ResourceBundle bundle;

    public TeamController(SalesSystemDAO dao) {
        this.dao = dao;
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Team controller is initialized");
        // Load application.properties file as a ResourceBundle
        bundle = ResourceBundle.getBundle("application");

        // Set the label text from properties file
        name.setText(bundle.getString("team.name"));
        leader.setText(bundle.getString("team.leader"));
        leaderEmail.setText(bundle.getString("team.leader.email"));
        members.setText(bundle.getString("team.members"));

    String cakePath = bundle.getString("team.cake");
    URL resourceUrl = getClass().getResource("/" + cakePath);
    if(resourceUrl != null) {
        Image cake = new Image(resourceUrl.toExternalForm());
        image.setImage(cake);
    }else{
        //System.out.println("Resource not found!");
        log.error("Resource not found");
    }

    }
}
