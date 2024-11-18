package ee.ut.math.tvt.salessystem.dao;
import ee.ut.math.tvt.salessystem.dataobjects.SoldItem;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import ee.ut.math.tvt.salessystem.dataobjects.Transaction;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

public class HibernateSalesSystemDAO implements SalesSystemDAO{
    private final EntityManagerFactory emf;
    private final EntityManager em;
    public HibernateSalesSystemDAO () {
        // if you get ConnectException / JDBCConnectionException then you
        // probably forgot to start the database before starting the application
        emf = Persistence.createEntityManagerFactory ("POS");
        em = emf.createEntityManager ();
    }
    // TODO implement missing methods
    public void close () {
        em.close ();
        emf.close ();
    }

    @Override
    public List<StockItem> findStockItems() {
        return em.createQuery("from StockItem", StockItem.class).getResultList();
    }

    @Override
    public StockItem findStockItem(long id) {
        List<StockItem> temporary = findStockItems();
        for(StockItem si : temporary){
            if(si.getId() == id) return si;
        }
        return null;
    }

    @Override
    public void saveStockItem(StockItem stockItem) {
        try {
            beginTransaction();
            em.merge(stockItem);
            commitTransaction();
        }
        catch (Exception e) {
            if (em.getTransaction().isActive()) {
                rollbackTransaction();
            }
            e.printStackTrace();
        }
    }

    @Override
    public void saveNewItem(StockItem newItem) {
        try {
            beginTransaction();
            em.persist(newItem);
            commitTransaction();
        }
        catch (Exception e) {
            if (em.getTransaction().isActive()) {
                rollbackTransaction();
            }
            e.printStackTrace();
        }
    }

    @Override
    public void removeStockItem(StockItem stockItem) {
        try {
            beginTransaction();
            StockItem managedItem = em.merge(stockItem); // attaching the entity to the persistence context
            em.remove(managedItem);
            commitTransaction();
        }
        catch (Exception e) {
            if (em.getTransaction().isActive()) {
                rollbackTransaction();
            }
            e.printStackTrace();
        }
    }

    @Override
    public void saveSoldItem(SoldItem item) {
        try {
            beginTransaction();
            em.persist(item);
            commitTransaction();
        }
        catch (Exception e) {
            if (em.getTransaction().isActive()) {
                rollbackTransaction();
            }
            e.printStackTrace();
        }
    }

    @Override
    public void beginTransaction () {
        em.getTransaction().begin ();
    }
    @Override
    public void rollbackTransaction () {
        em.getTransaction().rollback ();
    }
    @Override
    public void commitTransaction () {
        em.getTransaction().commit ();
    }
}
