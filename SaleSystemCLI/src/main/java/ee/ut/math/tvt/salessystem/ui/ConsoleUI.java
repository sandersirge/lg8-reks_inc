package ee.ut.math.tvt.salessystem.ui;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import ee.ut.math.tvt.salessystem.dao.InMemorySalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;
import ee.ut.math.tvt.salessystem.dataobjects.Transaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;

/**
 * A simple CLI (limited functionality).
 */
public class ConsoleUI {
    private static final Logger log = LogManager.getLogger(ConsoleUI.class);

    private final SalesSystemDAO dao;
    private final ShoppingCart cart;

    private StockItem stockItem;
    private ResourceBundle bundle;


    public ConsoleUI(SalesSystemDAO dao) {
        this.dao = dao;
        cart = new ShoppingCart(dao);
    }

    public static void main(String[] args) throws Exception {
        SalesSystemDAO dao = new InMemorySalesSystemDAO();
        ConsoleUI console = new ConsoleUI(dao);
        console.run();
    }

    /**
     * Run the sales system CLI with adding products :).
     */
    public void run() throws IOException {
        System.out.println("===========================");
        System.out.println("=       Sales System      =");
        System.out.println("===========================");
        printUsage();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("> ");
            processCommand(in.readLine().trim().toLowerCase());
            System.out.println("Done. ");
        }
    }
    private void addItem(){
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        try {
            Long id = 0L;
            System.out.println("Do you want to add a already existing product? Type 'yes' if so.");
            String existing = reader.readLine();
            if (existing.equals("yes")) {
                System.out.println("Enter product id:"); // Asks for id for an existing product
                id = Long.parseLong(reader.readLine());
                stockItem = dao.findStockItem(id);
                if (stockItem != null) {
                    System.out.print("Enter product quantity: ");
                    int quantity = Integer.parseInt(reader.readLine());
                    if (quantity > 0) {
                        stockItem.setQuantity(stockItem.getQuantity() + quantity);
                        System.out.println("Product added successfully with ID " + stockItem.getId());
                    }
                    else {
                        System.out.println("Quantity must be positive! Try again.");
                    }
                }
                else { // Used if-else statements because apparently nullpointerexception catching is not advised
                    log.error("User added an id that doesn't exist.");
                    System.out.println("Add an ID that exists.");
                }
            }
            // If user didn't enter yes, there won't be any need to ask for product ID, it's automatically generated
            else {
                System.out.print("Enter product name: ");
                String name = reader.readLine();

                System.out.print("Enter product description: ");
                String description = reader.readLine();

                System.out.print("Enter product price: ");
                double price = Double.parseDouble(reader.readLine());
                if (price > 0) {
                    System.out.print("Enter product quantity: ");
                    int quantity = Integer.parseInt(reader.readLine());

                    if (quantity > 0) {
                        stockItem = new StockItem(id, name, description, price, quantity); // Uses users input for ID. If ID isn't used for current products, the new product will be added using the next available ID
                        dao.saveStockItem(stockItem);
                        System.out.println("Product added successfully with ID " + stockItem.getId());
                    }
                    else {
                        System.out.println("Quantity must be positive! Try again.");
                    }
                }
                else {
                    System.out.println("Price must be positive! Try again.");
                }

            }

        } catch (IOException | NumberFormatException e) {
            log.error("Error while adding product: " + e.getMessage(), e);
            System.out.println("Failed to add product. Please check the input and try again.");
        }
    }


    private void showStock() {
        List<StockItem> stockItems = dao.findStockItems();
        System.out.println("-------------------------");
        for (StockItem si : stockItems) {
            System.out.println(si.getId() + " " + si.getName() + " " + si.getPrice() + "Euro (" + si.getQuantity() + " items)");
        }
        if (stockItems.size() == 0) {
            System.out.println("\tNothing");
        }
        System.out.println("-------------------------");
    }

    private void showCart() {
        double sum = 0;
        System.out.println("-------------------------");
        for (SoldItem si : cart.getAll()) {
            sum += si.getSum();
            System.out.println(si.getName() + " " + si.getPrice() + "Euro (" + si.getQuantity() + " items) Sum: " + si.getSum() + "Euro");
        }
        if (cart.getAll().size() == 0) {
            System.out.println("\tNothing");
        }
        System.out.println("Total price: " + sum + "€");
        System.out.println("-------------------------");
    }

    private void printUsage() {
        System.out.println("-------------------------");
        System.out.println("Usage:");
        System.out.println("h\t\tShow this help");
        System.out.println("w\t\tShow warehouse contents");
        System.out.println("c\t\tShow cart contents");
        System.out.println("a IDX NR \tAdd NR of stock item with index IDX to the cart");
        System.out.println("p\t\tPurchase the shopping cart");
        System.out.println("r\t\tReset the shopping cart");
        System.out.println("add\t\tAdd items to warehouse");
        System.out.println("t\t\tShow team info");
        System.out.println("his all/10/dates\t\tShow history");
        System.out.println("-------------------------");
    }
    private void showTeam() {
        bundle = ResourceBundle.getBundle("application");
        System.out.println("Team name: " + bundle.getString("team.name"));
        System.out.println("Team leader: " +bundle.getString("team.leader"));
        System.out.println("Team leader email: " + bundle.getString("team.leader.email"));
        System.out.println("Team members: " + bundle.getString("team.members"));
    }
    private void showHistory(){
        System.out.println("=== Transaction History ===");
        List<Transaction> history = cart.getTransactions();
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (Transaction trans : history){
                trans.showTransaction();
                trans.showTransactionInfo();
            }
        }
        System.out.println("===========================");
    }
    private void showHistoryLast10(){

        List<Transaction> history = cart.get10LastTransactions();
        if(history.isEmpty()) System.out.println("No transactions found.");
        else{
            for(Transaction trans : history){
                trans.showTransaction();
                trans.showTransactionInfo();
            }
            System.out.println("===========================");
            System.out.println("afnjksaf : " + cart.getAll());
        }
        //List<Transaction> history = cart.getTransactions();
        /*if (history.isEmpty()) {
            System.out.println("No transactions found.");
        } else if (history.size() > 9) {
            System.out.println("=== Transaction History ===");
            for (int i = history.size()-1; history.size()-11<i; i--) {
                Transaction trans = history.get(i);
                trans.showTransaction();
                trans.showTransactionInfo();
            }
            System.out.println("===========================");
        } else {
            showHistory();
        }*/
    }
    public void showHistoryDates(){
        List<Transaction> history = cart.getTransactions();

        if (history.isEmpty()) {
            System.out.println("=== Transaction History ===");
            System.out.println("No transactions found.");
            System.out.println("===========================");
            return;

        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        try {
            System.out.println("Insert start date (yyyy-mm-dd) or leave empty");
            LocalDate start = paraseDate(reader.readLine());
            System.out.println("Insert end date (yyyy-mm-dd) or leave empty");
            LocalDate end = paraseDate(reader.readLine());
            boolean found = false;
            System.out.println("=== Transaction History ===");
            if (start == null && end == null){
                System.out.println("No dates selected");
                return;
            } else if (start == null) {
                for (Transaction transaction : history){
                    LocalDate transDate = paraseDate(transaction.getDate());
                    if (transDate.isBefore(end)){
                        transaction.showTransaction();
                        transaction.showTransactionInfo();
                        found = true;
                    }
                    if (!found){
                        System.out.println("No transactions in this period");
                    }
                    System.out.println("===========================");
                }
            } else if (end == null) {
                for (Transaction transaction : history){
                    LocalDate transDate = paraseDate(transaction.getDate());
                    if (transDate.isAfter(start)){
                        transaction.showTransaction();
                        transaction.showTransactionInfo();
                        found = true;
                    }
                    if (!found){
                        System.out.println("No transactions in this period");
                    }
                    System.out.println("===========================");
                }
            } else {
                for (Transaction transaction : history) {
                    LocalDate transDate = paraseDate(transaction.getDate());
                    if (transDate.isAfter(start) && transDate.isBefore(end)) {
                        transaction.showTransaction();
                        transaction.showTransactionInfo();
                        found = true;
                    }
                    if (!found) {
                        System.out.println("No transactions in this period");
                    }
                    System.out.println("===========================");
                }
            }
        }catch (IOException | DateTimeException e) {
            log.error("Error while selecting dates: " + e.getMessage(), e);
            System.out.println("Failed to select date. Please check the input and try again.");
        }


    }
    private LocalDate paraseDate(String dateString){
        //Method to make dates comparable
        if (dateString.isEmpty()){
            return null;
        }
        try{
            return LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }catch (DateTimeException e){
            log.error("Invalid date format.");
            return null;
        }
    }

    private void processCommand(String command) {
        String[] c = command.split(" ");

        if (c[0].equals("h"))
            printUsage();
        else if (c[0].equals("q"))
            System.exit(0);
        else if (c[0].equals("w"))
            showStock();
        else if (c[0].equals("c"))
            showCart();
        else if (c[0].equals("p"))
            cart.submitCurrentPurchase();
        else if (c[0].equals("r"))
            cart.cancelCurrentPurchase();
        else if (c[0].equals("add")) {
            addItem();
        } else if (c[0].equals("t")) {
            showTeam();
        } else if (c[0].equals("his") && c.length == 2) {
            try {
                if (c[1].equals("all")) {
                    showHistory();
                } else if (c[1].equals("10")) {
                    showHistoryLast10();
                } else if (c[1].equals("dates")) {
                    showHistoryDates();
                }

            }catch (SalesSystemException | NoSuchElementException e) {
                log.error(e.getMessage(), e);
            }
        } else if (c[0].equals("a") && c.length == 3) {
            try {
                long idx = Long.parseLong(c[1]);
                int amount = Integer.parseInt(c[2]);
                StockItem item = dao.findStockItem(idx);
                if (item != null) {
                    cart.addItem(new SoldItem(item, amount));
                } else {
                    System.out.println("no stock item with id " + idx);
                }
            } catch (SalesSystemException | NoSuchElementException e) {
                log.error(e.getMessage(), e);
            }
        } else {
            System.out.println("unknown command");
        }
    }

}
