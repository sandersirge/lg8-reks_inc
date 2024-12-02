package ee.ut.math.tvt.salessystem.dataobjects;

import jakarta.persistence.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.CascadeType;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Entity
@Table(name = "TRANSACTION")
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SoldItem> items;
    @Column(name = "DATE")
    private LocalDate date;

    @Column(name = "TIME")
    private String time;
    @Column(name = "TOTAL_COST")
    private double totalCost;


    public Transaction(List<SoldItem> items) {
        LocalDateTime now = LocalDateTime.now();
        String str = String.valueOf(now);
        String[] ts = str.split("T");
        this.items = items;
        this.date = LocalDate.now();
        this.time = ts[1];
        this.totalCost = getTotal();
    }

    public Transaction() {

    }

    public double getTotal(){
        double total = 0;
        for (SoldItem item : items){
            total += item.getSum();
        }
        return total;
    }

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
