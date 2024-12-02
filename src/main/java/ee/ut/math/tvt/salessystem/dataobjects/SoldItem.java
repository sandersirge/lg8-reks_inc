package ee.ut.math.tvt.salessystem.dataobjects;


import jakarta.persistence.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.CascadeType;

import lombok.Getter;
import lombok.Setter;

/**
 * Already bought StockItem. SoldItem duplicates name and price for preserving history.
 */
@Setter
@Getter
@Entity
@Table(name = "SOLD_ITEM")
public class SoldItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "STOCK_ITEM_ID") // foreach sold item there is one stock item, but two different sold items can have the same stock item
    private StockItem stockItem;
    @ManyToOne
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;
    @Column(name = "NAME")
    private String name;
    @Column(name = "QUANTITY")
    private Integer quantity;
    @Column(name = "PRICE")
    private double price;


    public SoldItem() {
    }

    public SoldItem(StockItem stockItem, int quantity) {
        this.stockItem = stockItem;
        this.name = stockItem.getName();
        this.price = stockItem.getPrice();
        this.quantity = quantity;
    }

    public double getSum() {
        return price * ((double) quantity);
    }

    @Override
    public String toString() {
        return String.format("SoldItem{id=%d, name='%s'}", id, name);
    }
}
