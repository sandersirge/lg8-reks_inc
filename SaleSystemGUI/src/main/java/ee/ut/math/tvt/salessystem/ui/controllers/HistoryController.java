package ee.ut.math.tvt.salessystem.ui.controllers;

import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;
import ee.ut.math.tvt.salessystem.logic.Transaction;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.event.MouseEvent;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;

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
        startDate.setValue(LocalDate.now().minusDays(1));
        endDate.setValue(LocalDate.now());
        purchaseHistory.setPlaceholder(new Label("No purchases yet"));
        itemHistory.setPlaceholder(new Label("No content in table"));
        purchaseHistory.getSelectionModel().selectedItemProperty().addListener((
                (ObservableValue<? extends Transaction> obs, Transaction oldSelection, Transaction newSelection) -> {
                    if (newSelection != null) {
                        // Populate itemHistory based on the selected transaction
                        itemHistory.setItems(FXCollections.observableList(newSelection.getItems()));
                    } else {
                        // Display a placeholder if no transaction is selected
                        itemHistory.setPlaceholder(new Label("No content in table"));
                    }
                }));
    }

    /* tableView1.getSelectionModel().selectedItemProperty().addListener(
            (ObservableValue<? extends YourType1> obs, YourType1 oldSelection, YourType1 newSelection) -> {
                if (newSelection != null) {
                    updateSecondaryTable(newSelection);
                }
            }
        );*/

    public void showBetweenDatesButtonClicked(){
        if(purchaseHistory!=null) {
            purchaseHistory.setItems(FXCollections.observableList(shoppingCart.getBetweenDates(startDate.getValue(),endDate.getValue())));
        }
    } //TODO: make showBetweenDates work


    private void updateItemTable(Transaction transaction){
        System.out.println(transaction);
        if(transaction == null) itemHistory.setPlaceholder(new Label("No content in table"));
        else itemHistory.setItems(FXCollections.observableList(transaction.getItems()));
    }

    public void showLast10ButtonClicked(){
        if(purchaseHistory != null){
        purchaseHistory.setItems(FXCollections.observableList(shoppingCart.get10LastTransactions()));
            System.out.println(shoppingCart.get10LastSoldItems());

    }
    }

    public void AllButtonClicked(){
        if(purchaseHistory != null){
        purchaseHistory.setItems(FXCollections.observableList(shoppingCart.getTransactions()));

    }
    }
}
