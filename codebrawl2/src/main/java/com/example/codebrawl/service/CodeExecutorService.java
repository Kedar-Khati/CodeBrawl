package com.example.codebrawl.service;

import com.example.codebrawl.dto.CodeSubmission;
import org.springframework.stereotype.Service;

import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;

@Service
public class CodeExecutorService {

    private static final long TIME_LIMIT = 3; // seconds
    private static final String MEMORY_LIMIT = "128m";
    private static final Path SUBMISSION_DIR =
            Paths.get("/home/kedarkhati/Documents/Projects/Code-execution-engine");

    public List<String> execute(CodeSubmission codeSubmission, String uniqueName, String input, String expectedOutput) {
        List<String> codeOutput = new ArrayList<>();
        Path tempFile = null;
        Path uniqueDir = null;
        Process process = null;

        try {
            // 0. Ensure submission directory exists
            Files.createDirectories(SUBMISSION_DIR);
            System.out.println("Submission directory: " + SUBMISSION_DIR.toAbsolutePath());

            // 1. Create unique directory for this submission
            uniqueDir = SUBMISSION_DIR.resolve(uniqueName);
            Files.createDirectories(uniqueDir);
            System.out.println("Created unique directory: " + uniqueDir.toAbsolutePath());

            // 2. Create the code file in the unique directory
            String extension = getExtension(codeSubmission.getLanguage());
            String fileName = "Main" + extension;
            tempFile = uniqueDir.resolve(fileName);
            Files.write(tempFile, codeSubmission.getCode().getBytes());
            System.out.println("Created code file: " + tempFile.toAbsolutePath());
            System.out.println("File exists: " + Files.exists(tempFile));
            System.out.println("File size: " + Files.size(tempFile));

            // 3. Prepare Docker command
            List<String> command = getDockerCommand(codeSubmission.getLanguage(), uniqueName, fileName);
            System.out.println("Docker command: " + String.join(" ", command));

            // 4. Start process
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            process = pb.start();

            // 5. Write input
            if (input != null && !input.trim().isEmpty()) {
                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
                    writer.write(input);
                    writer.flush();
                    System.out.println("Input written: " + input);
                }
            }

            // 6. Read output with timeout handling
            StringBuilder outputBuilder = new StringBuilder();
            StringBuilder errorBuilder = new StringBuilder();
            Process finalProcess = process;

            // Output reader thread
            Thread outputThread = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(finalProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        outputBuilder.append(line).append("\n");
                        System.out.println("Process output: " + line);
                    }
                } catch (IOException e) {
                    System.err.println("Output reader error: " + e.getMessage());
                }
            });

            // Error reader thread (from process error stream)
            Thread errorThread = new Thread(() -> {
                try {
                    // Read from error stream separately
                    BufferedReader errorReader = new BufferedReader(new InputStreamReader(finalProcess.getErrorStream()));
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorBuilder.append(line).append("\n");
                        System.err.println("Process error: " + line);
                    }
                    errorReader.close();
                } catch (IOException e) {
                    System.err.println("Error reader error: " + e.getMessage());
                }
            });

            outputThread.start();
            errorThread.start();

            // 7. Wait for process to finish or timeout
            boolean finished = process.waitFor(TIME_LIMIT, TimeUnit.SECONDS);
            int exitCode = -1;
            if (finished) {
                exitCode = process.exitValue();
                System.out.println("Process finished with exit code: " + exitCode);
            } else {
                process.destroyForcibly();
                codeOutput.add("Time Limit Exceeded");
                codeOutput.add("failed");
                return codeOutput;
            }

            // Wait for reader threads to complete
            outputThread.join(1000);
            errorThread.join(1000);

            // 8. Process result
            String errorOutput = errorBuilder.toString().trim();
            String actualOutput = outputBuilder.toString().trim();

            System.out.println("Final output: '" + actualOutput + "'");
            System.out.println("Error output: '" + errorOutput + "'");
            System.out.println("Expected output: '" + expectedOutput + "'");

            // Check for compilation/execution errors first
            if (!errorOutput.isEmpty()) {
                codeOutput.add("Error: " + errorOutput);
                codeOutput.add("failed");
            } else if (exitCode != 0) {
                codeOutput.add("Process exited with code: " + exitCode);
                codeOutput.add("failed");
            } else {
                String status = actualOutput.equals(expectedOutput.trim()) ? "passed" : "failed";
                codeOutput.add(actualOutput.isEmpty() ? "No output" : actualOutput);
                codeOutput.add(status);
            }

        } catch (Exception e) {
            e.printStackTrace();
            codeOutput.add("System Error: " + e.getMessage());
            codeOutput.add("failed");
        } finally {
            // Cleanup: delete the unique directory recursively
            if (uniqueDir != null) {
                cleanupDirectory(uniqueDir);
                System.out.println("Cleaned up directory: " + uniqueDir);
            }

            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }

        return codeOutput;
    }

    private String getExtension(String language) {
        return switch (language.toLowerCase()) {
            case "python" -> ".py";
            case "cpp" -> ".cpp";
            case "java" -> ".java";
            case "javascript", "js" -> ".js";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private List<String> getDockerCommand(String language, String uniqueName, String fileName) {
        String memoryOption = "--memory=" + MEMORY_LIMIT;
        String volumeMount = SUBMISSION_DIR.toAbsolutePath() + ":/workspace";
        String uniqueDirPath = "/workspace/" + uniqueName;

        return switch (language.toLowerCase()) {
            case "python" -> Arrays.asList(
                    "docker", "run", "-i", "--rm", memoryOption,
                    "-v", volumeMount,
                    "python:3.10", "python", uniqueDirPath + "/" + fileName
            );
            case "cpp" -> Arrays.asList(
                    "docker", "run", "-i", "--rm", memoryOption,
                    "-v", volumeMount,
                    "gcc:latest", "bash", "-c",
                    "cd " + uniqueDirPath + " && g++ " + fileName + " -o program && ./program"
            );
            case "java" -> Arrays.asList(
                    "docker", "run", "-i", "--rm", memoryOption,
                    "-v", volumeMount,
                    "openjdk:17", "bash", "-c",
                    "cd " + uniqueDirPath + " && javac " + fileName + " && java Main"
            );
            case "javascript", "js" -> Arrays.asList(
                    "docker", "run", "-i", "--rm", memoryOption,
                    "-v", volumeMount,
                    "node:18", "node", uniqueDirPath + "/" + fileName
            );
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private void cleanupDirectory(Path directory) {
        try {
            if (Files.exists(directory)) {
                Files.walk(directory)
                        .sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                                System.out.println("Deleted: " + path);
                            } catch (IOException e) {
                                System.err.println("Failed to delete: " + path + " - " + e.getMessage());
                            }
                        });
            }
        } catch (IOException e) {
            System.err.println("Failed to walk directory: " + directory + " - " + e.getMessage());
        }
    }
}