import java.io.File;
import java.nio.file.Files;

public class FastCheck {
    public static void main(String[] args) {
        File folder = new File(".");
        search(folder);
    }
    
    private static void search(File file) {
        if (file.isDirectory()) {
            if (file.getName().equals(".git") || file.getName().equals(".gradle") || file.getName().equals("build")) {
                return;
            }
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    search(f);
                }
            }
        } else {
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
                if (content.contains("10.189.34") || content.contains("7021")) {
                    System.out.println("Found match in: " + file.getPath());
                    // Print lines containing the match
                    String[] lines = content.split("\n");
                    for (int i = 0; i < lines.length; i++) {
                        if (lines[i].contains("10.189.34") || lines[i].contains("7021")) {
                            System.out.println("  Line " + (i + 1) + ": " + lines[i].trim());
                        }
                    }
                }
            } catch (Exception e) {
                // Ignore unreadable binary files
            }
        }
    }
}
