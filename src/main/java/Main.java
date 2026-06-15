
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("$ ");
            String s = sc.nextLine();
            if(s.equals("exit")){
                System.exit(0);
            }
            if (s.length() >= 4 && s.substring(0,4).equals("echo")){
                System.out.println(s.substring(5));
                continue;
            }
            if (s.length() >= 4 && s.substring(0,4).equals("type")) {
               if(s.substring(5).equals("echo") || s.substring(5).equals("exit") || s.substring(5).equals("type")) 
                 System.out.println(s.substring(5)+" is a shell builtin");
                else 
                 System.out.println(s.substring(5)+": not found");
                continue;
            }
            System.out.println(s+": command not found");
        }
    }
}
