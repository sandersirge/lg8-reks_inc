package ee.ut.math.tvt.salessystem.logic;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;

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

    private static final Logger log = LogManager.getLogger(ShoppingCart.class);

    public ShoppingCart(SalesSystemDAO dao) {
        this.dao = dao;
    }

    public void addItemToShoppingCart(SoldItem item) {
        StockItem stockItem = dao.findStockItem(item.getStockItem().getId());
        if (item.getQuantity()<=stockItem.getQuantity()) {
            if (item.getQuantity() < 0) {
                throw new SalesSystemException("Quantity cannot be negative!");
            }

            for (SoldItem item1 : items) {

                if (item1.getStockItem().getId().equals(item.getStockItem().getId())) {
                    if (item.getQuantity() + item1.getQuantity() > stockItem.getQuantity()) {
                        throw new SalesSystemException("Quantity cannot be greater than stock item quantity!");
                    }else {
                        // Increase the quantity of the existing item in the cart
                        item1.setQuantity(item1.getQuantity() + item.getQuantity());
                    }
                    return;
                }
            }
            items.add(item);
        }
        else {
            throw new SalesSystemException("You want to buy too much! WE ARE SMALL SHOP, NOT PRISMA");
        }
        log.debug("Added " + item.getName() + " quantity of " + item.getQuantity());
    }

    public List<SoldItem> getAllItemsInCart() {
        return items;
    }

    public void cancelCurrentPurchase() {
        items.clear();
    }

    public double getAllItemsInCartSum(){
        double sum = 0;
        for (SoldItem item : items) {
            sum += item.getQuantity();
        }
        return sum;
    }

    public void submitCurrentPurchase() {
        dao.beginTransaction();
        Transaction transaction = new Transaction(new ArrayList<>(items));
        try {
            for (SoldItem item : items) {
                StockItem stockItem = dao.findStockItem(item.getStockItem().getId());
                if (stockItem != null) {

                    int newQuantity = stockItem.getQuantity() - item.getQuantity();
                    if (newQuantity < 0) {
                        throw new SalesSystemException("Not enough stock for item: " + stockItem.getName());
                    }
                    stockItem.setQuantity(newQuantity);

                    dao.saveExistingStockItem(stockItem);
                }
                item.setTransaction(transaction);

            }
            if(!items.isEmpty()) {
                dao.saveEntity(transaction);
                dao.commitTransaction();
            } else{
                throw new SalesSystemException("Shopping cart was empty, cancelling the purchase");
            }
            items.clear();
        } catch (Exception e) {
            dao.rollbackTransaction();
            throw e;
        }
    }


}
