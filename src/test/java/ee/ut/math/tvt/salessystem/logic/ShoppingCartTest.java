package ee.ut.math.tvt.salessystem.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ee.ut.math.tvt.salessystem.dao.InMemorySalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;

public class ShoppingCartTest {
    private ShoppingCart testCart;
    private SoldItem testSoldItem;
    private StockItem testStockItem;
    private SalesSystemDAO testDAO;
    @BeforeEach
    public void setUp() {
        testDAO = new InMemorySalesSystemDAO();
        testCart = new ShoppingCart(testDAO);
        testStockItem = new StockItem(1L, "Lays chips", "Potato chips", 11.0, 5);
    }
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
        // TODO: check that adding an existing item increases the quantity and the saveStockItem method of the DAO is not called
        int amountBeforeDAO = testDAO.findStockItem(1L).getQuantity();
        testSoldItem = new SoldItem(testStockItem, 1);
        testCart.addItem(testSoldItem);
        int amountAfterDAO = testDAO.findStockItem(1L).getQuantity();
        int amountBeforeCart = testCart.getAll().size();
        testCart.addItem(testSoldItem);
        int amountAfterCart = testCart.getAll().size();
        assertEquals(amountBeforeDAO - amountBeforeCart, amountAfterDAO - amountAfterCart);
    }
    @Test
    public void testAddingItemWithNegativeQuantity () {
        // TODO: check that adding an item with a negative quantity results in an exception
        testSoldItem = new SoldItem(testStockItem, -5);
        assertThrows(SalesSystemException.class, () -> {
            testCart.addItem(testSoldItem);
        });
    }
}