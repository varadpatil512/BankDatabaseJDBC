import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AccountManager {
    private Connection connection;
    private Scanner input;

    public AccountManager(Connection connection, Scanner input) {
        this.connection = connection;
        this.input = input;
    }

    public void debit_money(long account_number) {
        input.nextLine();
        System.out.print("Enter Amount:");
        double amount = input.nextDouble();
        input.nextLine();
        System.out.print("Enter Security Pin:");
        String pin=input.nextLine();

        String query="SELECT * FROM accounts WHERE account_number=? AND security_pin=?;";
        try {
            connection.setAutoCommit(false);
            if(account_number!=0){
                try(PreparedStatement preparedStatement= connection.prepareStatement(query)) {
                    preparedStatement.setLong(1, account_number);
                    preparedStatement.setString(2, pin);
                    ResultSet resultSet = preparedStatement.executeQuery();
                    if (resultSet.next()) {
                        double Balance = resultSet.getDouble("balance");

                        if (Balance >= amount) {
                            try(PreparedStatement preparedStatement1 = connection.prepareStatement("UPDATE accounts SET balance= balance - ? WHERE account_number=?;");) {
                                preparedStatement1.setDouble(1, amount);
                                preparedStatement1.setLong(2, account_number);
                                int rowsAffected = preparedStatement1.executeUpdate();
                                if (rowsAffected > 0) {
                                    System.out.println("Rs." + amount + " is Debited Successfully.");
                                    connection.setAutoCommit(true);
                                } else {
                                    System.out.println("Transaction Failed");
                                    connection.rollback();
                                    connection.setAutoCommit(true);
                                }
                            }
                        } else {
                            System.out.println("Insufficient Balance.");
                        }
                    } else {
                        System.out.println("Invalid Pin.");
                    }
                }
            }
        connection.setAutoCommit(true);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public void credit_money(long account_number) {
        input.nextLine();
        System.out.print("Enter Amount:");
        double amount = input.nextDouble();
        input.nextLine();
        System.out.print("Enter Security Pin:");
        String pin=input.nextLine();

        String query="SELECT * FROM accounts WHERE account_number=? AND security_pin=?;";
        try {
            connection.setAutoCommit(false);
            if(account_number!=0){
                try(PreparedStatement preparedStatement= connection.prepareStatement(query)) {
                    preparedStatement.setLong(1, account_number);
                    preparedStatement.setString(2, pin);
                    ResultSet resultSet = preparedStatement.executeQuery();
                    if (resultSet.next()) {
                        try(PreparedStatement preparedStatement1 = connection.prepareStatement("UPDATE accounts SET balance= balance + ? WHERE account_number=?;");) {
                            preparedStatement1.setDouble(1, amount);
                            preparedStatement1.setLong(2, account_number);
                            int rowsAffected = preparedStatement1.executeUpdate();
                            if (rowsAffected > 0) {
                                System.out.println("Rs." + amount + " is Credited Successfully.");
                                connection.setAutoCommit(true);
                            } else {
                                System.out.println("Transaction Failed");
                                connection.rollback();
                                connection.setAutoCommit(true);
                            }
                        }
                    } else {
                        System.out.println("Invalid Pin.");
                    }
                }
            }
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public void transfer_money(long sender_account_number) throws SQLException {
        input.nextLine();
        System.out.print("Enter The Account Number to Transfer:");
        long receiver_account_number= input.nextLong();
        System.out.print("Enter The Amount:");
        double amount= input.nextDouble();
        input.nextLine();
        System.out.print("Enter The Security Pin:");
        String pin= input.nextLine();

        String query="SELECT * FROM accounts WHERE account_number=? AND security_pin=?;";
        String debit_query="UPDATE accounts SET balance = balance - ? WHERE account_number=? ";
        String credit_query="UPDATE accounts SET balance = balance + ? WHERE account_number=?";
        try {
            connection.setAutoCommit(false);
            if (sender_account_number!= 0) {
                try(PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                    preparedStatement.setLong(1, sender_account_number);
                    preparedStatement.setString(2, pin);
                    try(ResultSet resultSet = preparedStatement.executeQuery()) {
                        if (resultSet.next()) {
                            double Balance = resultSet.getDouble("balance");
                            if (Balance >= amount) {
                                try(PreparedStatement debit_preparedStatement = connection.prepareStatement(debit_query);
                                    PreparedStatement credit_preparedStatement = connection.prepareStatement(credit_query);) {
                                    debit_preparedStatement.setDouble(1, amount);
                                    debit_preparedStatement.setLong(2, sender_account_number);
                                    credit_preparedStatement.setDouble(1, amount);
                                    credit_preparedStatement.setLong(2, receiver_account_number);
                                    int debit_row = debit_preparedStatement.executeUpdate();
                                    int credit_row = credit_preparedStatement.executeUpdate();

                                    if (debit_row > 0 && credit_row > 0) {
                                        System.out.println("Transaction Successful.");
                                        connection.setAutoCommit(true);
                                    } else {
                                        System.out.println("Transaction Failed.");
                                        connection.rollback();
                                        connection.setAutoCommit(true);
                                    }
                                }
                            } else {
                                System.out.println("Insufficient Balance.");
                            }
                        } else {
                            System.out.println("Invalid Security Pin.");
                        }
                    }
                }
            }
        }catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void get_balance(long Account_number){
        input.nextLine();
        System.out.print("Enter Security pin:");
        String pin=input.nextLine();

        String query="SELECT * FROM accounts WHERE account_number= ? AND security_pin= ?;";
        try(PreparedStatement preparedStatement= connection.prepareStatement(query)){
            preparedStatement.setLong(1,Account_number);
            preparedStatement.setString(2,pin);
            ResultSet resultSet= preparedStatement.executeQuery();

            if(resultSet.next()){
                System.out.println("Balance: Rs."+resultSet.getDouble("balance")+" Only");
            } else {
                System.out.println("Invalid Security Pin");
            }
        }catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
