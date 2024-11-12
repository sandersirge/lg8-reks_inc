package ee.ut.math.tvt.salessystem.logic;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ee.ut.math.tvt.salessystem.dataobjects.Transaction;
import lombok.Getter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class ShoppingCart {

    private final SalesSystemDAO dao;
    @Getter
    private final List<SoldItem> items = new ArrayList<>();
    @Getter
    private final List<Transaction> transactions = new ArrayList<>();

    private static final Logger log = LogManager.getLogger(ShoppingCart.class);

    public ShoppingCart(SalesSystemDAO dao) {
        this.dao = dao;
    }

    /**
     * Add new SoldItem to table.
     */

    public void addItem(SoldItem item) {
        StockItem stockItem = dao.findStockItem(item.getStockItem().getId());
        if (item.getQuantity()<=stockItem.getQuantity()) {
            if (item.getQuantity() < 0) { //Checks if item quantity is not negative
                throw new SalesSystemException("Quantity cannot be negative!");
            }

            for (SoldItem item1 : items) {

                if (item1.getStockItem().getId().equals(item.getStockItem().getId())) { //Checks if quantity in cart is lower than in stock
                    if (item.getQuantity() + item1.getQuantity() > stockItem.getQuantity()) {
                        throw new SalesSystemException("Quantity cannot be greater than stock item quantity!");
                    }
                    // Increase the quantity of the existing item in the cart
                    item1.setQuantity(item1.getQuantity() + item.getQuantity());
                    return;
                }
            }

            items.add(item);
        }
        else {
            log.error("You want to buy too much! WE ARE SMALL SHOP, NOT PRISMA");
        }
        log.debug("Added " + item.getName() + " quantity of " + item.getQuantity());
    }

    public List<SoldItem> getAll() {
        return items;
    }

    public void cancelCurrentPurchase() {
        items.clear();
    }

    public void submitCurrentPurchase() {
        dao.beginTransaction();
        try {
            for (SoldItem item : items) {
                // Find the corresponding stock item
                StockItem stockItem = dao.findStockItem(item.getStockItem().getId());
                if (stockItem != null) {
                    // Reduce the stock quantity
                    int newQuantity = stockItem.getQuantity() - item.getQuantity();
                    if (newQuantity < 0) {
                        throw new SalesSystemException("Not enough stock for item: " + stockItem.getName());
                    }
                    stockItem.setQuantity(newQuantity);
                    // Save the updated stock item
                    dao.saveStockItem(stockItem);
                    if (newQuantity == 0) {
                        log.debug("Item " + stockItem.getName() + " is out of stock and will be removed from warehouse.");
                        dao.removeStockItem(stockItem); // Implement this method in your DAO
                    }
                }
                // Save the sold item
                dao.saveSoldItem(item);

            }

            Transaction transaction = new Transaction(new ArrayList<>(items));
            transactions.add(transaction);

            dao.commitTransaction();
            items.clear();
        } catch (Exception e) {
            dao.rollbackTransaction();
            throw e;
        }
    }

    public List<Transaction> get10LastTransactions(){
        return transactions.subList(Math.max(transactions.size()-10,0),transactions.size());
    }
    public List<Transaction> getBetweenDates(LocalDate startDate, LocalDate endDate){
        List<Transaction> betweenDates = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if(!LocalDate.parse(transaction.getDate()).isBefore(startDate) && LocalDate.parse(transaction.getDate()).isBefore(endDate.plusDays(1))){
                betweenDates.add(transaction);
            }
        }
        return betweenDates;
    }
    public List<SoldItem> get10LastSoldItems(){
        return items.subList(Math.max(items.size()-10,0),items.size());
    }


}
