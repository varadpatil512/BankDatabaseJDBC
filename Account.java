import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Account {
    private Connection connection;
    private Scanner input;

    public Account(Connection connection, Scanner input) {
        this.connection = connection;
        this.input = input;
    }

    public long open_account(String email) {
        input.nextLine();
        System.out.print("Enter Your Name:");
        String name = input.nextLine();
        System.out.print("Set Your Security Pin(max 4 char.):");
        String pin = input.nextLine();
        System.out.print("Enter The Initial Amount:");
        double balance = input.nextDouble();

        String query = "INSERT into accounts Values (?,?,?,?,?);";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            long account_number=generate_account_number();
            preparedStatement.setLong(1, account_number);
            preparedStatement.setString(2, name);
            preparedStatement.setString(3, email);
            preparedStatement.setDouble(4, balance);
            preparedStatement.setString(5, pin);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                return account_number;
            } else {
                throw new RuntimeException("Account Creation Failed.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        throw new RuntimeException("Account Creation Failed.");
    }


    public long generate_account_number() {
        String query = "SELECT * FROM accounts ORDER BY account_number DESC;";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("account_number") + 1;
                } else {
                    return 40000100;
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 40000100;
    }

    public long get_account_number(String email) throws SQLException {
        String query = "SELECT * FROM accounts WHERE email= ?;";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, email);
            try(ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()) {
                    return resultSet.getLong("account_number");
                } else {
                    System.out.println("Account Number Doesn't exists");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        throw new RuntimeException("Account Number Does not exists.");
    }

    public boolean account_exists(String email) {
        String query = "SELECT * FROM accounts WHERE email= ?;";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, email);
            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
}
