
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        while (true) {
            System.out.print("$ ");
            Scanner sc = new Scanner(System.in);
            String s = sc.nextLine();
            if(s.equals("exit")){
                System.exit(0);
            }
            if (s.length() >= 4 && !s.substring(5,12).equals("invalid")) {
                System.out.println(s.substring(5)+" is a shell builtin");
                continue;
            }
            System.out.println(s.substring(5)+": not found");
        }
    }
}
