package ee.ut.math.tvt.salessystem.ui.controllers;

import com.sun.javafx.collections.ObservableListWrapper;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

public class StockController implements Initializable {

    private final SalesSystemDAO dao;

    @FXML
    private Button addItem;
    @FXML
    private TextField productName;
    @FXML
    private TextField productCode;
    @FXML
    private TextField productPrice;
    @FXML
    private TextField productQuantity;

    @FXML
    private TableView<StockItem> warehouseTableView;

    public StockController(SalesSystemDAO dao) {
        this.dao = dao;
    }
    private static final Logger log = LogManager.getLogger(StockController.class);
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.debug("StockController is initialized");
        refreshStockItems();
    }

    @FXML
    public void addItemClicked() {
        log.debug("add Item button is clicked in Stock Controller");
        try {
            Long id = null;
            if (!productCode.getText().trim().isEmpty()) { // Checks if the id field is empty or not
                id = Long.parseLong(productCode.getText()); // Parse the text to a long object
            }
            else { // Otherwise...
                id = 0L; // Changes the id to 0L, so it wouldn't trigger the NumberFormatException when checking if the product exists
            }
            StockItem stockItem = dao.findStockItem(id);
            if (stockItem != null) {
                int quantity = Integer.parseInt(productQuantity.getText());
                if (quantity < 1) throw new NumberFormatException();
                stockItem.setQuantity(stockItem.getQuantity() + quantity);
                log.debug("New quantity for item ID " + stockItem.getId() + ": " + stockItem.getQuantity());
            }
            else {
                String name = productName.getText();
                double price = Double.parseDouble(productPrice.getText());
                int quantity = Integer.parseInt(productQuantity.getText());
                if (quantity < 1 || price < 0) throw new NumberFormatException();

                stockItem = new StockItem(id, name, "description", price, quantity);
                log.debug("Added new item" + stockItem);
                dao.saveStockItem(stockItem);
            }
            clearInputFields();
            refreshStockItems();
        } catch (NumberFormatException e) {
            error("Wrong quantity or price", "Invalid input for price or quantity. Please enter valid numbers.");
            log.debug("Invalid input for price or quantity. Please enter valid numbers.");
            //System.out.println("Invalid input for price or quantity. Please enter valid numbers.");
        }
    }
    private void clearInputFields() {
        productName.clear();
        productCode.clear();
        productPrice.clear();
        productQuantity.clear();
    }

    @FXML
    public void refreshButtonClicked() {
        log.debug("refreshStockItems() is called");
        refreshStockItems();
    }

    private void refreshStockItems() {
        warehouseTableView.setItems(FXCollections.observableList(dao.findStockItems()));
        warehouseTableView.refresh();
    }
    private void error(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait(); // Shows the error until the user closes the pop-up window
    }
}
