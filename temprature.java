
import java.util.Scanner;
public class temprature{

    public static void main (String[]args){
    Scanner sc =new Scanner(System.in);

    System.out.println(" temprature in celsius");
    System.out.println(" temprature in Fahrenheit");
    System.out.println("CHOOSE BETWEEN (1 or 2)");

    Scanner choice = new Scanner(System.in);

    if (choice==1){
        System.out.println("Enter the temprature in celsius");
        double c =sc.nextDouble();
        double f = (c * 9/5) + 32;
        System.out.println("The temprature in Fahrenheit is: " + f);
    }
    else if (choice==2){
        System.out.println("Enter the temprature in Fahrenheit");
        double f =sc.nextDouble();
        double c = (f - 32) * 5/9;
        System.out.println("The temprature in Celsius is: " + c);
    }
    else{
        System.out.println("Invalid choice");




    }
 }
}   
