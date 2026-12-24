import java.util.Scanner;

public class SimpleInterest {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Principal: ");
        double p = sc.nextDouble();      // {variable: stores principal}

        System.out.print("Enter Rate: ");
        double r = sc.nextDouble();      // {variable: stores rate}

        System.out.print("Enter Time (years): ");
        int t = sc.nextInt();            // {int, because years are whole numbers}

        double si = (p * r * t) / 100;   // {arithmetic: * multiplies, / divides}

        System.out.println("Simple Interest = " + si);

        int wholeSI = (int) si;          // {TYPE CASTING: double to int, decimal part is cut off}
        System.out.println("Without decimals = " + wholeSI);
    }
}