package ee.ut.math.tvt.salessystem.ui.controllers;

import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;
import ee.ut.math.tvt.salessystem.logic.Transaction;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Encapsulates everything that has to do with the purchase tab (the tab
 * labelled "History" in the menu).
 */
public class HistoryController implements Initializable {

    private final SalesSystemDAO dao;

    private static final Logger log = LogManager.getLogger(HistoryController.class);

    private final ShoppingCart shoppingCart;
    @FXML
    private Button showBetweenDates;
    @FXML
    private Button showLast10;
    @FXML
    private Button showAll;
    @FXML
    private DatePicker startDate; // COULD BE WRONG, DOUBLE CHECK
    @FXML
    private DatePicker endDate; // COULD BE WRONG, DOUBLE CHECK
    @FXML
    private TableView<Transaction> purchaseHistory; //TODO: waits until we create Transaction class
    @FXML
    private TableView<SoldItem> itemHistory;

    public HistoryController(SalesSystemDAO dao, ShoppingCart shoppingCart) {
        this.dao = dao;
        this.shoppingCart = shoppingCart;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        purchaseHistory.setPlaceholder(new Label("No purchases yet"));
        itemHistory.setPlaceholder(new Label("No purchases yet"));
    }

    public void showBetweenDatesButtonClicked(){
        if(purchaseHistory!=null) {
            purchaseHistory.setItems(FXCollections.observableList(shoppingCart.get10LastTransactions()));
            itemHistory.setItems(FXCollections.observableList(shoppingCart.get10LastSoldItems()));
        }
    } //TODO: make showBetweenDates work

    public void showLast10ButtonClicked(){
        if(purchaseHistory != null){
        purchaseHistory.setItems(FXCollections.observableList(shoppingCart.get10LastTransactions()));
            System.out.println(shoppingCart.get10LastSoldItems());
        itemHistory.setItems(FXCollections.observableList(shoppingCart.get10LastSoldItems()));
    }
    }

    public void AllButtonClicked(){
        if(purchaseHistory != null){
        purchaseHistory.setItems(FXCollections.observableList(shoppingCart.getTransactions()));
        itemHistory.setItems(FXCollections.observableList(shoppingCart.getAll()));
    }
    }
}
