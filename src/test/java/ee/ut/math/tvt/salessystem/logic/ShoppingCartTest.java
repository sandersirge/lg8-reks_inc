package ee.ut.math.tvt.salessystem.logic;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ee.ut.math.tvt.salessystem.dao.InMemorySalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShoppingCartTest {
    private ShoppingCart testCart;
    private SoldItem testSoldItem;
    private StockItem testExistingStockItem;
    private StockItem testNewStockItem;
    private SalesSystemDAO testDAO;
    @BeforeEach
    public void setUp() {
        testDAO = new InMemorySalesSystemDAO();
        testCart = new ShoppingCart(testDAO);
        testExistingStockItem = new StockItem(1L, "Lays chips", "Potato chips", 11.0, 5);
        testNewStockItem = new StockItem(5L, "Estrella chips", "Potato chips", 11.0, 5);
    }
    @Test
    public void testAddingItemBeginsAndCommitsTransaction () {
        // Check that methods beginTransaction and commitTransaction are both called exactly once and in that order
        SalesSystemDAO mockDAO = mock(InMemorySalesSystemDAO.class);
        testCart = new ShoppingCart(mockDAO);
        when(mockDAO.findStockItem(1L)).thenReturn(testExistingStockItem);
        testSoldItem = new SoldItem(testExistingStockItem, 1);

        testCart.addItem(testSoldItem);

        assertDoesNotThrow(() -> testCart.submitCurrentPurchase());

        InOrder inOrder = inOrder(mockDAO);
        inOrder.verify(mockDAO).beginTransaction();
        inOrder.verify(mockDAO).commitTransaction();
    }
    @Test
    public void testAddingNewItem () {
        // Check that a new item is saved through the DAO
        int DAOamountBefore = testDAO.findStockItems().size();
        testDAO.saveNewItem(testNewStockItem);
        int DAOamountAfter = testDAO.findStockItems().size();
        assertEquals(DAOamountBefore + 1, DAOamountAfter);
    }
    @Test
    public void testAddingExistingItem () {
        // Check that adding a new item increases the quantity and the saveStockItem method of the DAO is not called
        testDAO.saveNewItem(testNewStockItem);
        int amountBeforeDAO = testDAO.findStockItem(5L).getQuantity();
        testSoldItem = new SoldItem(testNewStockItem, 1);
        testCart.addItem(testSoldItem);
        int amountAfterDAO = testDAO.findStockItem(1L).getQuantity();
        int amountBeforeCart = testCart.getAll().size();
        testCart.addItem(testSoldItem);
        int amountAfterCart = testCart.getAll().size();
        assertEquals(amountBeforeDAO - amountBeforeCart, amountAfterDAO - amountAfterCart);
    }
    @Test
    public void testAddingItemWithNegativeQuantity () {
        // Check that adding an item with a negative quantity results in an exception
        testSoldItem = new SoldItem(testExistingStockItem, -5);
        assertThrows(SalesSystemException.class, () -> {
            testCart.addItem(testSoldItem);
        });
    }
}