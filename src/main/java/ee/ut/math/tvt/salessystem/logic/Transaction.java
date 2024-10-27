package ee.ut.math.tvt.salessystem.logic;

import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Transaction {
    private final List<SoldItem> items;
    private final LocalDateTime date;
    //private final LocalDateTime time;
    private final double totalCost;

    public Transaction(List<SoldItem> items) {
//        DateTimeFormatter date = DateTimeFormatter.ofPattern("yyyy-MM-dd");
//        DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();
        this.items = items;
        this.date = now;
        //this.time = LocalDateTime.parse(time.format(now));
        this.totalCost = getTotal();
    }

    public double getTotal(){
        double total = 0;
        for (SoldItem item : items){
            total += item.getSum();
        }
        return total;
    }
    public void showTransaction(){
        System.out.println("Date: " + date + " Total: " + totalCost);
    }
    public void showTransactionInfo(){
        double sum = 0;
        System.out.println("-------------------------");
        for (SoldItem si : items) {
            sum += si.getSum();
            System.out.println(si.getName() + " " + si.getPrice() + "Euro (" + si.getQuantity() + " items) Sum: " + si.getSum() + "Euro");
        }
        System.out.println("Total price: " + sum + "€");
        System.out.println("-------------------------");
    }

}
