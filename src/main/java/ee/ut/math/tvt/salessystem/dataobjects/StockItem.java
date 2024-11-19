package ee.ut.math.tvt.salessystem.dataobjects;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Stock item.
 */
@Setter
@Getter
@Entity
@Table(name = "STOCK_ITEM")
public class StockItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", updatable = false, nullable = false)
    private Long id;
    @Column(name = "NAME")
    private String name;
    @Column(name="PRICE")
    private double price;
    @Column(name = "DESCRIPTION")
    private String description;
    @Column(name="QUANTITY")
    private int quantity;

    @Version @Column(name= "VERSION")
    private Integer version;

    public StockItem() {
    }

    public StockItem(Long id, String name, String desc, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.description = desc;
        this.price = price;
        this.quantity = quantity;
    }
    public StockItem( String name, String desc, double price, int quantity) {
        this.name = name;
        this.description = desc;
        this.price = price;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return String.format("StockItem{id=%d, name='%s'}", id, name);
    }
}
