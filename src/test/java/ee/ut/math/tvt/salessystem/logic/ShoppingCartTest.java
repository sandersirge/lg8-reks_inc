package ee.ut.math.tvt.salessystem.logic;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import ee.ut.math.tvt.salessystem.dataobjects.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ee.ut.math.tvt.salessystem.dao.InMemorySalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import org.mockito.InOrder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShoppingCartTest {
    private ShoppingCart testCart;
    private SoldItem testSoldItem;
    private StockItem testExistingStockItem;
    private SalesSystemDAO testDAO;

    @BeforeEach
    public void setUp() {
        testDAO = new InMemorySalesSystemDAO();
        testCart = new ShoppingCart(testDAO);
        testExistingStockItem = testDAO.findStockItem(1L);
        testSoldItem = new SoldItem(testExistingStockItem, 1);
    }



    @Test
    public void testAddingNewItem () {
        // check that the new item is added to the shopping cart
        int CartAmountBefore = testCart.getAllItemsInCart().size();
        testCart.addItemToShoppingCart(testSoldItem);
        int CartAmountAfter = testCart.getAllItemsInCart().size();

        assertEquals(CartAmountBefore + 1, CartAmountAfter);
    }

    @Test
    public void testAddingExistingItem () {
        // check that adding an existing item increases the quantity
        testCart.addItemToShoppingCart(testSoldItem);
        int CartAmountBefore = testCart.getAllItemsInCart().size();
        int ItemAmountBefore = testCart.getAllItemsInCart().get(0).getQuantity();
        testCart.addItemToShoppingCart(testSoldItem);
        int CartAmountAfter = testCart.getAllItemsInCart().size();
        int ItemAmountAfter = testCart.getAllItemsInCart().get(0).getQuantity();

        assertEquals(CartAmountBefore, CartAmountAfter);
        assertEquals(ItemAmountBefore + 1, ItemAmountAfter);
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
        // check that an exception is thrown if the quantity of the added item is larger than the quantity in the warehouse
        testSoldItem = new SoldItem(testExistingStockItem, 6);

        assertThrows(SalesSystemException.class, () -> {
            testCart.addItemToShoppingCart(testSoldItem);
        });
    }

    @Test
    public void testAddingItemWithQuantitySumTooLarge() {
        // check that an exception is thrown if the sum of the quantity of the added item and the quantity already in the shopping cart is larger than the quantity in the warehouse

        testCart.addItemToShoppingCart(testSoldItem);
        testSoldItem = new SoldItem(testExistingStockItem, 5);

        assertThrows(SalesSystemException.class, () -> {
            testCart.addItemToShoppingCart(testSoldItem);
        });
    }



    @Test
    public void testSubmittingCurrentPurchaseDecreasesStockItemQuantity() {
        // check that submitting the current purchase decreases the quantity of all StockItems

        int testQuantity = 1;
        StockItem testExistingStockItem2 = testDAO.findStockItem(2L);
        testSoldItem = new SoldItem(testExistingStockItem, testQuantity);
        SoldItem testSoldItem2 = new SoldItem(testExistingStockItem2, testQuantity);

        testCart.addItemToShoppingCart(testSoldItem);
        testCart.addItemToShoppingCart(testSoldItem2);
        int beforeStockItemQuantity1 = testExistingStockItem.getQuantity();
        int beforeStockItemQuantity2 = testExistingStockItem2.getQuantity();
        testCart.submitCurrentPurchase();
        int afterStockItemQuantity1 = testExistingStockItem.getQuantity();
        int afterStockItemQuantity2 = testExistingStockItem2.getQuantity();

        assertEquals(beforeStockItemQuantity1 - testQuantity, afterStockItemQuantity1);
        assertEquals(beforeStockItemQuantity2 - testQuantity, afterStockItemQuantity2);
    }
    @Test
    public void testSubmittingCurrentPurchaseBeginsAndCommitsTransaction () {
        // Check that methods beginTransaction and commitTransaction are both called exactly once and in that order
        SalesSystemDAO mockDAO = mock(InMemorySalesSystemDAO.class);
        testCart = new ShoppingCart(mockDAO);
        when(mockDAO.findStockItem(1L)).thenReturn(testExistingStockItem);

        testCart.addItemToShoppingCart(testSoldItem);

        assertDoesNotThrow(() -> testCart.submitCurrentPurchase());

        InOrder inOrder = inOrder(mockDAO);
        inOrder.verify(mockDAO).beginTransaction();
        inOrder.verify(mockDAO).commitTransaction();
    }
    @Test
    public void testSubmittingCurrentOrderCreatesHistoryItem() {
        // check that a new HistoryItem is saved and that it contains the correct SoldItems
        int transactionsSizeBefore = testDAO.getAllTransactions().size();
        testCart.addItemToShoppingCart(testSoldItem);
        testCart.submitCurrentPurchase();
        int transactionsSizeAfter = testDAO.getAllTransactions().size();
        Transaction transaction = testDAO.getAllTransactions().get(0);

        assertEquals(transactionsSizeBefore + 1, transactionsSizeAfter);
        assertEquals(testSoldItem, transaction.getItems().get(0));
    }
    @Test
    public void testSubmittingCurrentOrderSavesCorrectTime() {
        // check that the timestamp on the created HistoryItem is set correctly (for example has only a small difference to the current time.
        testCart.addItemToShoppingCart(testSoldItem);
        LocalDate beforeSubmitDate = LocalDate.now();
        LocalTime beforeSubmitTime = LocalTime.now();
        testCart.submitCurrentPurchase();

        List<Transaction> transactions = testDAO.getAllTransactions();
        Transaction transaction = transactions.get(0);
        LocalDate transactionDate = transaction.getDate();
        System.out.println(beforeSubmitDate);
        System.out.println(beforeSubmitTime);
        LocalTime transactionTime = LocalTime.parse(transaction.getTime().split("\\.")[0], DateTimeFormatter.ofPattern("HH:mm:ss"));
        assertEquals(beforeSubmitDate, transactionDate);

        long differenceInSeconds = ChronoUnit.SECONDS.between(beforeSubmitTime, transactionTime);
        assertTrue(differenceInSeconds <= 5);

    }
    @Test
    public void testCancellingOrder() {
        // check that canceling an order (with some items) and then submitting a new order (with some different items) only saves the items from the new order (with canceled items are discarded)
        StockItem testExistingStockItem2 = testDAO.findStockItem(2L);
        SoldItem testSoldItem2 = new SoldItem(testExistingStockItem2, 1);
        testCart.addItemToShoppingCart(testSoldItem);
        testCart.cancelCurrentPurchase();

        testCart.addItemToShoppingCart(testSoldItem2);
        testCart.submitCurrentPurchase();

        int transactionsSizeAfter = testDAO.getAllTransactions().size();
        assertEquals(1, transactionsSizeAfter);

        Transaction transaction = testDAO.getAllTransactions().get(0);
        assertEquals(1, transaction.getItems().size());
        assertEquals(testSoldItem2, transaction.getItems().get(0));
    }
    @Test
    public void testCancellingOrderQuanititesUnchanged() {
        // check that after canceling an order the quantities of the related StockItems are not changed
        int amountTestExistingStockItemBefore = testDAO.findStockItem(1L).getQuantity();

        testCart.addItemToShoppingCart(testSoldItem);
        testCart.cancelCurrentPurchase();
        int amountTestExistingStockItemAfter = testDAO.findStockItem(1L).getQuantity();

        assertEquals(amountTestExistingStockItemBefore, amountTestExistingStockItemAfter);
    }
}