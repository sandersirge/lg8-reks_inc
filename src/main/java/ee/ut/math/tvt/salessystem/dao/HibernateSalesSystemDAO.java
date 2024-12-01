package ee.ut.math.tvt.salessystem.dao;
import ee.ut.math.tvt.salessystem.dataobjects.StockItem;
import ee.ut.math.tvt.salessystem.dataobjects.Transaction;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;
import java.util.List;

import static org.hibernate.query.sqm.tree.SqmNode.log;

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

        return em.createQuery("from StockItem stockItem WHERE stockItem.quantity > 0", StockItem.class).getResultList();

    }

    @Override
    public StockItem findStockItem(long id) {
        StockItem foundItem = em.find(StockItem.class, id);
        return foundItem;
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
    public <T> void saveEntity(T entity) {
        try {
            beginTransaction();
            em.persist(entity);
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
        if (!em.getTransaction().isActive()) {
            em.getTransaction().begin();
        }else{
            log.debug("Transaction is already active.");
        }
    }
    @Override
    public void rollbackTransaction () {
        if(em.getTransaction().isActive()) {
            try {
                em.getTransaction().rollback();
            }catch(Exception e){
                log.debug("Rollback Failed");
            }
        }
    }
    @Override
    public void commitTransaction () {
        if(!em.getTransaction().isActive()){
            em.getTransaction().begin();
        }
        em.getTransaction().commit ();
    }
    @Override
    public List<Transaction> getTransactions(){
        return em.createQuery("from Transaction", Transaction.class).getResultList();
    }
    public List<Transaction> get10LastTransactions(){
        return em.createQuery("from Transaction ORDER BY id desc limit 10",Transaction.class).getResultList();

    }
    @Override
    public List<Transaction> getBetweenDates(LocalDate startDate, LocalDate endDate){
        if(startDate == null && endDate == null) return getTransactions();
        else if(startDate == null) {
            return em.createQuery("from Transaction t where  t.date <= :endDate",Transaction.class)
                    .setParameter("endDate", endDate).getResultList();
        }else if(endDate == null){
            return em.createQuery("from Transaction t where t.date >= :startDate",Transaction.class)
                    .setParameter("startDate", startDate).getResultList();
        }else {
            return em.createQuery("from Transaction t where t.date >= :startDate and t.date <= :endDate", Transaction.class)
                    .setParameter("startDate", startDate)
                    .setParameter("endDate", endDate).getResultList();
        }
    }
}
