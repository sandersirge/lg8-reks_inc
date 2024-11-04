package ee.ut.math.tvt.salessystem.dao;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class InMemorySalesSystemDAO implements SalesSystemDAO {

    private boolean beginCalled = false;
    private boolean commitCalled = false;
    private final List<StockItem> stockItemList;
    @Getter
    private final List<SoldItem> soldItemList;
    private Long lastId;


    public InMemorySalesSystemDAO() {
        List<StockItem> items = new ArrayList<StockItem>();
        items.add(new StockItem(1L, "Lays chips", "Potato chips", 11.0, 5));
        items.add(new StockItem(2L, "Chupa-chups", "Sweets", 8.0, 8));
        items.add(new StockItem(3L, "Frankfurters", "Beer sauseges", 15.0, 12));
        items.add(new StockItem(4L, "Free Beer", "Student's delight", 0.0, 100));
        this.stockItemList = items;
        this.soldItemList = new ArrayList<>();
        this.lastId = 4L;
    }

    @Override
    public List<StockItem> findStockItems() {
        return stockItemList;
    }

    @Override
    public StockItem findStockItem(long id) {
        for (StockItem item : stockItemList) {
            if (item.getId() == id)
                return item;
        }
        return null;
    }

    @Override
    public void removeStockItem(StockItem stockItem) {
        stockItemList.remove(stockItem);
    }

    @Override
    public void saveSoldItem(SoldItem item) {
        soldItemList.add(item);
    }

    @Override
    public void saveNewItem(StockItem newItem) {
        if (newItem.getId() == 0L) { // If the ID wasn't an input by an user
            // Generate a new ID automatically
            lastId++;
            newItem.setId(lastId); // Set the new ID
        }
        stockItemList.add(newItem);
    }
    public void saveStockItem(StockItem stockItem) {
        // Check if the stock item already exists
        StockItem existingItem = findStockItem(stockItem.getId());
        if (existingItem != null) {
            // Update the existing item
            existingItem.setName(stockItem.getName());
            existingItem.setDescription(stockItem.getDescription());
            existingItem.setPrice(stockItem.getPrice());
            existingItem.setQuantity(stockItem.getQuantity());
        } else {
            saveNewItem(stockItem);
        }
    }

    ;

    @Override
    public void beginTransaction() {
        if (beginCalled) throw new SalesSystemException("Transaction has already begun!");
        beginCalled = true;
    }

    @Override
    public void rollbackTransaction() {
        if (!beginCalled) throw new SalesSystemException("Cannot rollback transaction! There are no active transactions!");
    }

    @Override
    public void commitTransaction() {
        if (!beginCalled) throw new SalesSystemException("Transaction has not begun! Cannot commit anything!");
        if (commitCalled) throw new SalesSystemException("Transaction has already been commited!");
        commitCalled = true;
    }
}
