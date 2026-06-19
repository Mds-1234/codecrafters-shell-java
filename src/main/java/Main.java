
import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String[] pathDirs = System.getenv("PATH").split(":");

        PrintStream originalOut = System.out;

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

            List<String> parts = parseArguments(input);
            if (parts.isEmpty()) {
                continue;
            }

            int redirectIndex = -1;
            for (int i = 0; i < parts.size(); i++) {
                if (parts.get(i).equals(">") || parts.get(i).equals("1>")) {
                    redirectIndex = i;
                    break;
                }
            }

            File outputFile = null;
            List<String> commandArgs = parts;

            if (redirectIndex != -1 && redirectIndex + 1 < parts.size()) {
                String outputPath = parts.get(redirectIndex + 1);
                outputFile = new File(outputPath);
                commandArgs = parts.subList(0, redirectIndex);
            }

            if (commandArgs.isEmpty()) {
                continue;
            }

            String commandName = commandArgs.get(0);

            if (outputFile != null) {
                PrintStream fileOut = new PrintStream(outputFile);
                System.setOut(fileOut);
            }

            if (commandName.equals("exit")) {
                System.exit(0);
            }

            if (commandName.equals("echo")) {
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i < commandArgs.size(); i++) {
                    sb.append(commandArgs.get(i));
                    if (i < commandArgs.size() - 1) {
                        sb.append(" ");
                    }
                }
                System.out.println(sb.toString());
                resetStdout(originalOut);
                continue;
            }

            if (commandName.equals("type")) {
                if (commandArgs.size() < 2) {
                    resetStdout(originalOut);
                    continue;
                }
                String cmd = commandArgs.get(1);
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
                resetStdout(originalOut);
                continue;
            }

            if (commandName.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
                resetStdout(originalOut);
                continue;
            }

            if (commandName.equals("cd")) {
                if (commandArgs.size() > 1) {
                    String path = commandArgs.get(1);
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
                resetStdout(originalOut);
                continue;
            }
            resetStdout(originalOut);

            File executableFile = null;
            for (String path : pathDirs) {
                File file = new File(path, commandName);
                if (file.exists() && file.canExecute()) {
                    executableFile = file;
                    break;
                }
            }

            if (executableFile != null) {
                ProcessBuilder pb = new ProcessBuilder(commandArgs);

                Map<String, String> env = pb.environment();
                env.put("PATH", executableFile.getParent() + ":" + System.getenv("PATH"));

                if (outputFile != null) {
                    pb.redirectOutput(outputFile);
                    pb.redirectError(ProcessBuilder.Redirect.INHERIT); 
                } else {
                    pb.inheritIO();
                }

                Process process = pb.start();
                process.waitFor();
            } else {
                System.out.println(commandName + ": command not found");
            }
        }
    }

    private static void resetStdout(PrintStream originalOut) {
        if (System.out != originalOut) {
            System.out.flush();
            System.out.close();
            System.setOut(originalOut);
        }
    }

    private static List<String> parseArguments(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;
        boolean hasContent = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (inSingleQuotes) {
                if (c == '\'') {
                    inSingleQuotes = false;
                    hasContent = true;
                } else {
                    currentToken.append(c);
                }
            } else if (inDoubleQuotes) {
                if (c == '\\') {
                    if (i + 1 < input.length()) {
                        char next = input.charAt(i + 1);
                        if (next == '"' || next == '\\' || next == '$' || next == '`') {
                            currentToken.append(next);
                            i++;
                        } else {
                            currentToken.append(c);
                        }
                        hasContent = true;
                    } else {
                        currentToken.append(c);
                        hasContent = true;
                    }
                } else if (c == '"') {
                    inDoubleQuotes = false;
                    hasContent = true;
                } else {
                    currentToken.append(c);
                }
            } else {
                if (c == '\\') {
                    if (i + 1 < input.length()) {
                        i++;
                        currentToken.append(input.charAt(i));
                        hasContent = true;
                    }
                } else if (c == '\'') {
                    inSingleQuotes = true;
                    hasContent = true;
                } else if (c == '"') {
                    inDoubleQuotes = true;
                    hasContent = true;
                } else if (Character.isWhitespace(c)) {
                    if (currentToken.length() > 0 || hasContent) {
                        tokens.add(currentToken.toString());
                        currentToken.setLength(0);
                        hasContent = false;
                    }
                } else {
                    currentToken.append(c);
                }
            }
        }

        if (currentToken.length() > 0 || hasContent) {
            tokens.add(currentToken.toString());
        }

        return tokens;
    }
}
