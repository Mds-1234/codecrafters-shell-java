import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String s = sc.nextLine();

            // exit builtin
            if (s.equals("exit")) {
                System.exit(0);
            }

            // echo builtin
            if (s.startsWith("echo ")) {
                System.out.println(s.substring(5));
                continue;
            }

            // type builtin
            if (s.startsWith("type ")) {
                String cmd = s.substring(5);

                if (cmd.equals("echo")
                        || cmd.equals("exit")
                        || cmd.equals("type")) {

                    System.out.println(cmd + " is a shell builtin");
                } else {
                    String executablePath = null;

                    for (String path : System.getenv("PATH").split(":")) {
                        File file = new File(path, cmd);

                        if (file.exists() && file.canExecute()) {
                            executablePath = file.getAbsolutePath();
                            break;
                        }
                    }

                    if (executablePath != null) {
                        System.out.println(cmd + " is " + executablePath);
                    } else {
                        System.out.println(cmd + ": not found");
                    }
                }

                continue;
            }

            // External command execution
            String[] parts = s.split(" ");
            String executablePath = null;

            for (String path : System.getenv("PATH").split(":")) {
                File file = new File(path, parts[0]);

                if (file.exists() && file.canExecute()) {
                    executablePath = file.getAbsolutePath();
                    break;
                }
            }

            if (executablePath != null) {
                List<String> command = new ArrayList<>();
                command.add(executablePath);

                for (int i = 1; i < parts.length; i++) {
                    command.add(parts[i]);
                }

                ProcessBuilder pb = new ProcessBuilder(command);
                pb.inheritIO();

                Process process = pb.start();
                process.waitFor();
            } else {
                System.out.println(parts[0] + ": command not found");
            }
        }
    }
}