package ee.ut.math.tvt.salessystem.ui;

import ee.ut.math.tvt.salessystem.SalesSystemException;
import ee.ut.math.tvt.salessystem.dao.HibernateSalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.InMemorySalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;
import ee.ut.math.tvt.salessystem.ui.services.HistoryService;
import ee.ut.math.tvt.salessystem.ui.services.WarehouseService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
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

    private final WarehouseService warehouseService;
    private final HistoryService historyService;

    private ResourceBundle bundle;


    public ConsoleUI(SalesSystemDAO dao) {
        this.dao = dao;
        cart = new ShoppingCart(dao);
        this.warehouseService = new WarehouseService(dao);
        this.historyService = new HistoryService(cart, dao);
    }

    public static void main(String[] args) throws Exception {
        SalesSystemDAO dao = new InMemorySalesSystemDAO();
        ConsoleUI console = new ConsoleUI(dao);
        console.run();
    }

    public void run() throws IOException {
        System.out.println("===========================");
        System.out.println("=       Sales System      =");
        System.out.println("===========================");
        log.info("CLI is running");
        printHelp();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("> ");
            processCommand(in.readLine().trim().toLowerCase());
            log.debug("");
            System.out.println("Done. ");
        }
    }

    private void addItemToWarehouse() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        try {
            System.out.println("Do you want to add an existing product? Type 'yes' if so.");
            String existing = reader.readLine().trim().toLowerCase();

            if ("yes".equals(existing)) {
                log.debug("User wants to add an existing product.");
                System.out.print("Enter product ID: ");
                Long id = Long.parseLong(reader.readLine());
                System.out.print("Enter quantity: ");
                int quantity = Integer.parseInt(reader.readLine());

                warehouseService.addExistingItemToWarehouse(id, quantity);
                System.out.println("Existing product updated successfully.");
            }
            else {
                log.debug("User wants to add a new product.");
                System.out.print("Enter product name: ");
                String name = reader.readLine();
                System.out.print("Enter product description: ");
                String description = reader.readLine();
                System.out.print("Enter product price: ");
                double price = Double.parseDouble(reader.readLine());
                System.out.print("Enter product quantity: ");
                int quantity = Integer.parseInt(reader.readLine());

                warehouseService.addNewItemToWarehouse(name, description, price, quantity); // Kutsume teenust
                System.out.println("New product added successfully.");
            }
        } catch (IOException e) {
            log.error("Error while reading input: " + e.getMessage(), e);
            System.out.println("Failed to add item. Please try again.");
        } catch (IllegalArgumentException e) {
            log.error("Invalid input: " + e.getMessage());
            System.out.println(e.getMessage());
        }
    }


    private void showStock() {
        List<StockItem> stockItems = dao.findStockItems();
        System.out.println("-------------------------");
        for (StockItem si : stockItems) {
            System.out.println(si.getId() + " " + si.getName() + " " + si.getPrice() + "Euro (" + si.getQuantity() + " items)");
        }
        if (stockItems.isEmpty()) {
            System.out.println("\tNothing");
        }
        System.out.println("-------------------------");
    }

    private void showShoppingCart() {
        System.out.println("-------------------------");
        for (SoldItem si : cart.getAllItemsInCart()) {
            System.out.println(si.getName() + " " + si.getPrice() + "Euro (" + si.getQuantity() + " items) Sum: " + si.getSum() + "Euro");
        }
        if (cart.getAllItemsInCart().isEmpty()) {
            System.out.println("\tNothing");
        }
        System.out.println("Total price: " + cart.getAllItemsInCartSum() + "€");
        System.out.println("-------------------------");
    }

    private void printHelp() {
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


    private void processCommand(String command) {
        String[] c = command.split(" ");

        if (c[0].equals("h")) {
            log.debug("printHelp() is called");
            printHelp();
        } else if (c[0].equals("q")) {
            log.debug("Application is closing");
            System.exit(0);
        }else if (c[0].equals("w")) {
            log.debug("showStock() is called");
            showStock();
        }else if (c[0].equals("c")) {
            log.debug("showShoppingCart is called");
            showShoppingCart();
        }else if (c[0].equals("p")){
            log.debug("cart.submitCurrentPurchase() is called");
            try{
                cart.submitCurrentPurchase();
            }catch (SalesSystemException e){
                log.debug("Shopping cart has nothing in it, cancelling purchase");
                cart.cancelCurrentPurchase();
                System.out.println();
            }
        }else if (c[0].equals("r")) {
            log.debug("cart.cancelCurrentPurchase() is called");
            cart.cancelCurrentPurchase();
        }else if (c[0].equals("add")) {
            log.debug("addItemToWarehouse() is called");
            addItemToWarehouse();
        } else if (c[0].equals("t")) {
            log.debug("showTeam() is called");
            showTeam();
        } else if (c[0].equals("his") && c.length == 2) {
            try {
                if (c[1].equals("all")) {
                    log.debug("showHistoryAll() is called (shows all the history)");
                    historyService.showHistoryAll();
                } else if (c[1].equals("10")) {
                    log.debug("showHistoryLast10() is called");
                    historyService.showHistoryLast10();
                } else if (c[1].equals("dates")) {
                    log.debug("showHistoryDates() is called");
                    historyService.showHistoryDates();
                }
            }catch (SalesSystemException | NoSuchElementException e) {
                log.debug("Command wasn't found");
            }
        } else if (c[0].equals("a") && c.length == 3) {
            try {
                log.debug("Short version of adding item to the cart is called");
                long idx = Long.parseLong(c[1]);
                int amount = Integer.parseInt(c[2]);
                StockItem item = dao.findStockItem(idx);
                if (item != null) {
                    cart.addItemToShoppingCart(new SoldItem(item, amount));
                } else {
                    log.debug("user tried to add product with unknown id");
                    System.out.println("no stock item with id " + idx);
                }
            } catch (SalesSystemException | NoSuchElementException e) {
                log.debug("User tried to add product to cart but the command was wrong");
                System.out.println(e.getMessage());
            } catch (NumberFormatException e){
                log.debug("User gave wrong quantity");
                System.out.println("Use numbers for index and quantity field");
            }
        } else {
            System.out.println("unknown command");
        }
    }

}
