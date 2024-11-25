package ee.ut.math.tvt.salessystem.ui.services;

import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;


public class WarehouseService {
    private final SalesSystemDAO dao;

    public WarehouseService(SalesSystemDAO dao) {
        this.dao = dao;
    }


    public void addExistingItem(Long id, int quantity) {
        StockItem stockItem = dao.findStockItem(id);
        if (stockItem == null) {
            throw new IllegalArgumentException("Item with ID " + id + " does not exist.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        stockItem.setQuantity(stockItem.getQuantity() + quantity);
        dao.saveStockItem(stockItem);
    }

    public void addNewItem(String name, String description, double price, int quantity) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be positive.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        StockItem newItem = new StockItem(name, description, price, quantity);
        dao.saveStockItem(newItem);
    }
}

