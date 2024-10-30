package ee.ut.math.tvt.salessystem.logic;

import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;

import java.time.LocalDateTime;
import java.util.List;

public class Transaction {
    private final List<SoldItem> items;
    private final String date;
    private final String time;
    private final double totalCost;


    public Transaction(List<SoldItem> items) {
        LocalDateTime now = LocalDateTime.now();
        String str = String.valueOf(now);
        String[] ts = str.split("T");
        this.items = items;
        this.date = ts[0];
        this.time = ts[1];
        this.totalCost = getTotal();
    }

    public double getTotal(){
        double total = 0;
        for (SoldItem item : items){
            total += item.getSum();
        }
        return total;
    }
    public String getDate(){
        return date;
    }
    public String getTime(){return time;}
    public double getCost(){ return totalCost; }


    public void showTransaction(){
        System.out.println("Date: " + date + " Time: " + time + " Total: " + totalCost);
    }
    public void showTransactionInfo(){
        double sum = 0;
        System.out.println("-------------------------");
        for (SoldItem si : items) {
            sum += si.getSum();
            System.out.println("Id: " + si.getId() +" " +si.getName() + " " + si.getPrice() + "€ (" + si.getQuantity() + " items) Sum: " + si.getSum() + "€");
        }
        System.out.println("Total price: " + sum + "€");
        System.out.println("-------------------------");
    }

}
