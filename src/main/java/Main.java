import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String[] pathDirs = System.getenv("PATH").split(":");

        while (true) {
            System.out.print("$ ");
            System.out.flush();
            
            if (!sc.hasNextLine()) {
                break;
            }
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+");
            String commandName = parts[0];

            if (commandName.equals("exit")) {
                System.exit(0);
            }

            if (commandName.equals("echo")) {
                if (input.length() > 5) {
                    System.out.println(input.substring(5));
                } else {
                    System.out.println();
                }
                continue;
            }

            if (commandName.equals("type")) {
                String cmd = parts[1];
                if (cmd.equals("echo") || cmd.equals("exit") || cmd.equals("type") || cmd.equals("pwd") || cmd.equals("cd")) {
                    System.out.println(cmd + " is a shell builtin");
                } else {
                    String foundPath = null;
                    for (String path : pathDirs) {
                        File file = new File(path, cmd);
                        if (file.exists() && file.canExecute()) {
                            foundPath = file.getAbsolutePath();
                            break;
                        }
                    }
                    if (foundPath != null) {
                        System.out.println(cmd + " is " + foundPath);
                    } else {
                        System.out.println(cmd + " not found");
                    }
                }
                continue;
            }
            
            if (commandName.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
                continue;
            }

            if (commandName.equals("cd")) {
                if (parts.length > 1) {
                    String path = parts[1];
                    File targetDirectory;

                    if (path.startsWith("/")) {
                        targetDirectory = new File(path);
                    } else if (path.equals("~")) {
                        targetDirectory = new File(System.getenv("HOME"));
                    } else {
                        targetDirectory = new File(System.getProperty("user.dir"), path);
                    }

                    if (targetDirectory.exists() && targetDirectory.isDirectory()) {
                        System.setProperty("user.dir", targetDirectory.getCanonicalPath());
                    } else {
                        System.out.println("cd: " + path + ": No such file or directory");
                    }
                }
                continue;
            }

            File executableFile = null;
            for (String path : pathDirs) {
                File file = new File(path, commandName);
                if (file.exists() && file.canExecute()) {
                    executableFile = file;
                    break;
                }
            }

            if (executableFile != null) {
                List<String> commandArgs = new ArrayList<>();
                commandArgs.add(commandName);

                for (int i = 1; i < parts.length; i++) {
                    commandArgs.add(parts[i]);
                }

                ProcessBuilder pb = new ProcessBuilder(commandArgs);

                Map<String, String> env = pb.environment();
                env.put("PATH", executableFile.getParent() + ":" + System.getenv("PATH"));

                pb.inheritIO();
                Process process = pb.start();
                process.waitFor();
            } else {
                System.out.println(commandName + ": command not found");
            }
        }
    }
}