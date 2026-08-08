import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.function.Predicate;

public class User {
    private Connection connection;
    private Scanner input;

    public User(Connection connection, Scanner input) {
        this.connection = connection;
        this.input = input;
    }

    public void register() throws SQLException{
        input.nextLine();
        System.out.print("Enter Your Name:");
        String name=input.nextLine();
        System.out.print("Enter Your Email:");
        String email=input.nextLine();
        System.out.print("Set Your Password:");
        String password=input.nextLine();

        String query="INSERT into user Values (?,?,?);";
        try(PreparedStatement preparedStatement= connection.prepareStatement(query)) {
            if(!user_exist(email)){
                preparedStatement.setString(1,name);
                preparedStatement.setString(2,email);
                preparedStatement.setString(3,password);

                int rowsAffected=preparedStatement.executeUpdate();

                if (rowsAffected>0){
                    System.out.println("Registration Successful.Please Login");
                } else {
                    System.out.println("Registration Failed.");
                }
            } else {
                System.out.println("You Already Have Account.Please Login.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public String login() throws SQLException{
        input.nextLine();
        System.out.print("Enter Your Email:");
        String email=input.nextLine();
        System.out.print("Enter Your Password:");
        String password=input.nextLine();

        String query="SELECT * FROM user WHERE email= ? AND password= ?;";
        try(PreparedStatement preparedStatement= connection.prepareStatement(query)) {
            preparedStatement.setString(1,email);
            preparedStatement.setString(2,password);

            try(ResultSet resultSet=preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return email;
                } else {
                    return null;
                }
            }
        }catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    public boolean user_exist(String email){
        String query="SELECT * FROM user WHERE email=?";
        try(PreparedStatement preparedStatement= connection.prepareStatement(query)) {
            preparedStatement.setString(1,email);
            try(ResultSet resultSet=preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        }catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }


}
