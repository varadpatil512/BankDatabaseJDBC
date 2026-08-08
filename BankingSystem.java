import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class BankingSystem {
    private static final String url="jdbc:mysql://localhost:3306/bank_db";
    private static final String username="root";
    private static final String password="Admin@123";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e){
            System.out.println(e.getMessage());
        }
        try(Scanner input=new Scanner(System.in);
            Connection connection = DriverManager.getConnection(url,username,password)) {

            User user = new User(connection,input);
            Account account = new Account(connection,input);
            AccountManager accountManager = new AccountManager(connection,input);
            String email;
            long account_number;

            while (true){
                System.out.println("***Welcome To Banking System***\n");
                System.out.println("1.Register");
                System.out.println("2.Login");
                System.out.println("3.Exit");
                System.out.print("Enter Your Choice:");
                int choice= input.nextInt();

                switch (choice){
                    case 1:
                        user.register();
                        break;
                    case 2:
                        email=user.login();
                        if(email!=null){
                            System.out.println("\nUser Logged In Successfully.");
                            if(!account.account_exists(email)){
                                System.out.println("1.Open New Bank Account");
                                System.out.println("2.Exit");
                                System.out.print("Enter Your Choice:");
                                int inner_choice= input.nextInt();
                                if (inner_choice==1){
                                    account_number=account.open_account(email);
                                    System.out.println("Account Opened Successfully.");
                                    System.out.println("Your Account Number is "+account_number);
                                } else {
                                    break;
                                }

                            }

                            account_number=account.get_account_number(email);
                            System.out.println(account_number);
                            while (true){
                            System.out.println();
                            System.out.println("1.Debit Money");
                            System.out.println("2.Credit Money");
                            System.out.println("3.Transfer Money");
                            System.out.println("4.Check Balance");
                            System.out.println("5.Log Out");
                            System.out.print("Enter Your Choice:");
                            int inner_choice= input.nextInt();
                                switch (inner_choice){
                                    case 1:
                                        accountManager.debit_money(account_number);
                                        break;
                                    case 2:
                                        accountManager.credit_money(account_number);
                                        break;
                                    case 3:
                                        accountManager.transfer_money(account_number);
                                        break;
                                    case 4:
                                        accountManager.get_balance(account_number);
                                        break;
                                    case 5:
                                        System.out.println("\nTHANK YOU FOR USING BANKING SYSTEM");
                                        return;
                                    default:
                                        System.out.println("Enter Valid Choice");
                                        break;
                                }
                            }
                        } else {
                            System.out.println("Incorrect Email or Password");
                        }
                    case 3:
                        System.out.println("\n*THANK YOU FOR USING BANKING SYSTEM*");
                        return;
                    default:
                        System.out.println("Enter Valid Choice");
                        break;
                }
            }

        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}