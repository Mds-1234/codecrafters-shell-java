
import java.io.File;
import java.util.Scanner;
public class Main {

    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("$ ");
            String s = sc.nextLine();
            if (s.equals("exit")) {
                System.exit(0);
            }
            if (s.length() >= 4 && s.substring(0, 4).equals("echo")) {
                System.out.println(s.substring(5));
                continue;
            }
            if (s.length() >= 4 && s.substring(0, 4).equals("type")) {
                String cmd = s.substring(5);

                if (cmd.equals("echo")
                        || cmd.equals("exit")
                        || cmd.equals("type")) {

                    System.out.println(cmd + " is a shell builtin");
                } else {
                    String[] paths = System.getenv("PATH").split(":");
                    boolean found = false;

                    for (String path : paths) {
                        File file = new File(path, cmd);

                        if (file.exists() && file.canExecute()) {
                            System.out.println(cmd + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }
                }

                continue;
            }
            System.out.println(s + ": command not found");
        }
    }
}
