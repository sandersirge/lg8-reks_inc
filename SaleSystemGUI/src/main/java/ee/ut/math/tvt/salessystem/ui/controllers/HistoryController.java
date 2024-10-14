package ee.ut.math.tvt.salessystem.ui.controllers;

import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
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

    private Button showBetweenDates;

    private Button showLast10;

    private Button showAll;

    private DatePicker startDate; // COULD BE WRONG, DOUBLE CHECK

    private DatePicker endDate; // COULD BE WRONG, DOUBLE CHECK

    //private TableView<Transaction> purchaseHistory; TODO: waits until we create Transaction class

    private TableView<SoldItem> itemHistory;

    public HistoryController(SalesSystemDAO dao, ShoppingCart shoppingCart) {
        this.dao = dao;
        this.shoppingCart = shoppingCart;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO: implement
    }

    //public void showBetweenDatesButtonClicked() TODO: make showBetweenDates work

    //public void showLast10ButtonClicked() TODO: make showLast10 work

    //public void AllButtonClicked() TODO: make showAll work
}
