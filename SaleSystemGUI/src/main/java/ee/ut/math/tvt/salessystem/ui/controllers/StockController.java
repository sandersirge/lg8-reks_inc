package ee.ut.math.tvt.salessystem.ui.controllers;

import com.sun.javafx.collections.ObservableListWrapper;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        refreshStockItems();
    }

    @FXML
    public void addItemClicked() {
        try {
            String name = productName.getText();
            double price = Double.parseDouble(productPrice.getText());
            int quantity = Integer.parseInt(productQuantity.getText());

            StockItem newItem = new StockItem(0L, name, "description", price, quantity);
            dao.saveNewItem(newItem);

            clearInputFields();
            refreshStockItems();
        } catch (NumberFormatException e) {
            System.out.println("Invalid input for price or quantity. Please enter valid numbers.");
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
        refreshStockItems();
    }

    private void refreshStockItems() {
        warehouseTableView.setItems(FXCollections.observableList(dao.findStockItems()));
        warehouseTableView.refresh();
    }
}
