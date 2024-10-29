package ee.ut.math.tvt.salessystem.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class InMemorySalesSystemDAOTest {
    @Test
    public void testAddingItemBeginsAndCommitsTransaction () {
        // TODO: check that methods beginTransaction and commitTransaction are both called exactly once and in that order
    }
    @Test
    public void testAddingNewItem () {
        // TODO: check that a new item is saved through the DAO
    }
    @Test
    public void testAddingExistingItem () {
        // TODO: check that adding a new item increases the quantity and the saveStockItem method of the DAO is not called
    }
    @Test
    public void testAddingItemWithNegativeQuantity () {
        // TODO: check that adding an item with a negative quantity results in an exception
        SalesSystemDAO testDAO = new InMemorySalesSystemDAO();
        StockItem test = new StockItem(1L, "Lays chips", "Potato chips", 11.0, -5);
        assertThrows(IllegalArgumentException.class, () -> {
            testDAO.saveStockItem(test);
        });
        StockItem test2 = new StockItem(1L, "Lays chips", "Potato chips", 11.0, 5);
        SoldItem test3 = new SoldItem(test2,-5);
        ShoppingCart testShoppingCart = new ShoppingCart(testDAO);
        assertThrows(IllegalArgumentException.class, () -> {
            testShoppingCart.addItem(test3);
        });
    }
}