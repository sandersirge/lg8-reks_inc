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
    public void testAddingNewItem () {
        // TODO: Check that a new item is saved through the DAO
        int DAOamountBefore = testDAO.findStockItems().size();
        testDAO.saveNewStockItem(testNewStockItem);
        int DAOamountAfter = testDAO.findStockItems().size();
        assertEquals(DAOamountBefore + 1, DAOamountAfter);
    }

    @Test
    public void testAddingExistingItem () {
        // TODO: Check that adding a new item increases the quantity and the saveExistingStockItem method of the DAO is not called
        testDAO.saveNewStockItem(testNewStockItem);
        int amountBeforeDAO = testDAO.findStockItem(5L).getQuantity();
        testSoldItem = new SoldItem(testNewStockItem, 1);
        testCart.addItemToShoppingCart(testSoldItem);
        int amountAfterDAO = testDAO.findStockItem(1L).getQuantity();
        int amountBeforeCart = testCart.getAllItemsInCart().size();
        testCart.addItemToShoppingCart(testSoldItem);
        int amountAfterCart = testCart.getAllItemsInCart().size();
        assertEquals(amountBeforeDAO - amountBeforeCart, amountAfterDAO - amountAfterCart);
    }

    @Test
    public void testAddingItemWithNegativeQuantity () {
        // Check that adding an item with a negative quantity results in an exception
        testSoldItem = new SoldItem(testExistingStockItem, -5);
        assertThrows(SalesSystemException.class, () -> {
            testCart.addItemToShoppingCart(testSoldItem);
        });
    }

    @Test
    public void testAddingItemWithQuantityTooLarge() {
        // TODO: check that an exception is thrown if the quantity of the added item is larger than the quantity in the warehouse
        testSoldItem = new SoldItem(testExistingStockItem, 6);
        assertThrows(SalesSystemException.class, () -> {
            testCart.addItemToShoppingCart(testSoldItem);
        });
    }

    @Test
    public void testAddingItemWithQuantitySumTooLarge() {
        // TODO: check that an exception is thrown if the sum of the quantity of the added item and the quantity already in the shopping cart is larger than the quantity in the warehouse
        testSoldItem = new SoldItem(testExistingStockItem, 1);
        testCart.addItemToShoppingCart(testSoldItem);
        testSoldItem = new SoldItem(testExistingStockItem, 5);
        assertThrows(SalesSystemException.class, () -> {
            testCart.addItemToShoppingCart(testSoldItem);
        });
    }



    @Test
    public void testSubmittingCurrentPurchaseDecreasesStockItemQuantity() {
        // TODO: check that submitting the current purchase decreases the quantity of all StockItems
    }
    @Test
    public void testSubmittingCurrentPurchaseBeginsAndCommitsTransaction () {
        // Check that methods beginTransaction and commitTransaction are both called exactly once and in that order
        SalesSystemDAO mockDAO = mock(InMemorySalesSystemDAO.class);
        testCart = new ShoppingCart(mockDAO);
        when(mockDAO.findStockItem(1L)).thenReturn(testExistingStockItem);
        testSoldItem = new SoldItem(testExistingStockItem, 1);

        testCart.addItemToShoppingCart(testSoldItem);

        assertDoesNotThrow(() -> testCart.submitCurrentPurchase());

        InOrder inOrder = inOrder(mockDAO);
        inOrder.verify(mockDAO).beginTransaction();
        inOrder.verify(mockDAO).commitTransaction();
    }
    @Test
    public void testSubmittingCurrentOrderCreatesHistoryItem() {
        // TODO: check that a new HistoryItem is saved and that it contains the correct SoldItems
    }
    @Test
    public void testSubmittingCurrentOrderSavesCorrectTime() {
        // TODO: check that the timestamp on the created HistoryItem is set correctly (for example has only a small difference to the current time)
    }
    @Test
    public void testCancellingOrder() {
        // TODO: check that canceling an order (with some items) and then submitting a new order (with some different items) only saves the items from the new order (with canceled items are discarded)
    }
    @Test
    public void testCancellingOrderQuanititesUnchanged() {
        // TODO: check that after canceling an order the quantities of the related StockItems are not changed
    }
}