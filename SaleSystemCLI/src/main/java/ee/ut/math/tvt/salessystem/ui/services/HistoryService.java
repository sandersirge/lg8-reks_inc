package ee.ut.math.tvt.salessystem.ui.services;

import ee.ut.math.tvt.salessystem.dao.HibernateSalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.InMemorySalesSystemDAO;
import ee.ut.math.tvt.salessystem.dao.SalesSystemDAO;
import ee.ut.math.tvt.salessystem.dataobjects.Transaction;
import ee.ut.math.tvt.salessystem.logic.ShoppingCart;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryService {
    private final SalesSystemDAO dao;
    private final ShoppingCart cart;

    public HistoryService(ShoppingCart cart, SalesSystemDAO dao) {
        this.cart = cart;
        this.dao = dao;
    }
    public void showHistory(){
        System.out.println("=== Transaction History ===");
        List<Transaction> history = dao.getTransactions();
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
    public void showHistoryLast10(){

        List<Transaction> history = dao.get10LastTransactions();
        if(history.isEmpty()) System.out.println("No transactions found.");
        else{
            for(Transaction trans : history){
                trans.showTransaction();
                trans.showTransactionInfo();
            }
            System.out.println("===========================");
        }
    }
    public void showHistoryDates(){
        List<Transaction> history = dao.getTransactions();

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
            boolean IsInMemory = dao.getClass() == InMemorySalesSystemDAO.class;
            if(!IsInMemory){
                history = dao.getBetweenDates(start,end);
                for (Transaction transaction : history){
                    if (history.isEmpty()){
                        System.out.println("No transactions in this period");
                    }else {
                        transaction.showTransaction();
                        System.out.print(" ");
                        transaction.showTransactionInfo();
                    }
                    System.out.println("===========================");
                }
                return;
            }
            if (start == null && end == null){
                System.out.println("No dates selected");
                return;
            } else if (start == null) {
                for (Transaction transaction : history){
                    LocalDate transDate = transaction.getDate();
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
                    LocalDate transDate = transaction.getDate();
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
                    LocalDate transDate = transaction.getDate();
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
            //log.error("Error while selecting dates: " + e.getMessage(), e);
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
            //log.error("Invalid date format.");
            return null;
        }
    }
}

