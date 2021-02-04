import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;


public class WordCopier {

    private static final String OC_LITERACY_GEN = "/src/app/src/main/content/oc-literacy-gen/";
    private static File imageFolder;
    private static File literacyGenFolder;
    private static File wordComponents;
    private static String unitName;

    public static void main(String[] args) {
        try {
            String pathToMain = openFileDialog("Please select your savadd folder", true, null);
            if (pathToMain == null) throw new NullPointerException();
            checkPathAndRetrieveFiles(pathToMain);
            unitName = checkAndRetrieveUnitName();
            String pathToText = openFileDialog("Please select csv", false,
                    new FileNameExtensionFilter("CSV FILES", "csv", "csv"));
            if (pathToText == null) throw new NullPointerException();
            Files.lines(Paths.get(pathToText)).forEach(line -> {
                try {
                    String[] lineSeparated = line.split(",");
                    String wordId = lineSeparated[0], wordText = lineSeparated[3];
                    String wordIdSpaceRemoved = wordText.replace(' ', '_').replace('\u200C', '_');
                    copyImageIfExist(wordId, wordIdSpaceRemoved);
                    copyRegSound(wordId, wordIdSpaceRemoved);
//                    copyLetSound(wordId, wordIdSpaceRemoved);
//                    copyLetETPA(wordId, wordIdSpaceRemoved);
                    appendToWordComponents(wordIdSpaceRemoved, wordText, unitName);
                    System.out.print(Color.GREEN_BOLD);
//                    System.out.println("FINISHED");
                    System.out.print(Color.RESET);
                } catch (Exception e) {
                    handleException(e);
                }
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    private static void appendToWordComponents(String wordTextSpaceRemoved, String wordText, String unitName) throws IOException {
        String textToWrite = String.format("<word id=\"fc_%s_%s\">%s</word>\n", unitName, wordTextSpaceRemoved, wordText);
        Files.write(Paths.get(wordComponents.getPath()), textToWrite.getBytes(), StandardOpenOption.APPEND);
    }

    private static void copyLetETPA(String wordId, String wordText) throws IOException {
        File sourceFile = new File(literacyGenFolder.getPath(), String.format("%s.etpa", wordId.replace("fc_", "fc_let_")));
        File desFile = new File(literacyGenFolder.getPath(),
                "fc_let_" + unitName + "_" + wordText + ".etpa");
        if (sourceFile.exists())
            Files.copy(Paths.get(sourceFile.getPath()), Paths.get(desFile.getPath()), StandardCopyOption.REPLACE_EXISTING);
        else
            printFileNotFound(sourceFile.getName());
    }

    private static void printFileNotFound(String fileName) {
        System.out.print("The file '");
        System.out.print(Color.MAGENTA_BOLD);
        System.out.print(fileName);
        System.out.print(Color.RESET);
        System.out.print("' not found... skipping...\n");
    }

    private static void copyLetSound(String wordId, String wordText) throws IOException {
        File sourceFile = new File(literacyGenFolder.getPath(), String.format("%s.m4a", wordId.replace("fc_", "fc_let_")));
        File desFile = new File(literacyGenFolder.getPath(),
                "fc_let_" + unitName + "_" + wordText + ".m4a");
        if (sourceFile.exists())
            Files.copy(Paths.get(sourceFile.getPath()), Paths.get(desFile.getPath()), StandardCopyOption.REPLACE_EXISTING);
        else
            printFileNotFound(sourceFile.getName());
    }

    private static void copyRegSound(String wordId, String wordText) throws IOException {
        File sourceFile = new File(literacyGenFolder.getPath(), String.format("%s.m4a", wordId));
        File desFile = new File(literacyGenFolder.getPath(),
                "fc_" + unitName + "_" + wordText + ".m4a");
        if (sourceFile.exists())
            Files.copy(Paths.get(sourceFile.getPath()), Paths.get(desFile.getPath()), StandardCopyOption.REPLACE_EXISTING);
        else
            printFileNotFound(sourceFile.getName());
    }

    private static void copyImageIfExist(String wordId, String wordText) throws IOException {
        File sourceFile = new File(imageFolder.getPath(), String.format("%s.png", wordId));
        File desFile = new File(imageFolder.getPath(),
                "fc_" + unitName + "_" + wordText + ".png");
        if (sourceFile.exists())
            Files.copy(Paths.get(sourceFile.getPath()), Paths.get(desFile.getPath()), StandardCopyOption.REPLACE_EXISTING);
//        else
//            printFileNotFound(sourceFile.getName());
    }

    private static void handleException(Exception e) {
        System.err.println("there was an error!!!");
        System.err.println("Please restart...");
        System.exit(0);
    }

    private static String checkAndRetrieveUnitName() throws Exception {
        System.out.print("Please enter your unit's name");
        System.out.print(Color.YELLOW_UNDERLINED);
        System.out.print("(like makesylword)");
        System.out.print(Color.RESET);
        System.out.println(":\t");
        Scanner scanner = new Scanner(System.in);
        String unitName = scanner.next();
        System.out.print(Color.BLUE_BOLD);
        System.out.println("Checking if the input is right...");
        System.out.print(Color.RESET);
        if (unitName.isEmpty()) throw new Exception();
        System.out.print(Color.GREEN_BOLD);
        System.out.println("OK");
        System.out.print(Color.RESET);
        return unitName;
    }

    private static void checkPathAndRetrieveFiles(String pathToMain) throws FileNotFoundException {
        System.out.print(Color.BLUE_BOLD);
        System.out.println("Checking if the path is right...");
        System.out.print(Color.RESET);
        imageFolder = makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "img/shared_3", pathToMain));
        literacyGenFolder = makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa", pathToMain));
        wordComponents = makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa/wordcomponents.xml", pathToMain));
        System.out.print(Color.GREEN_BOLD);
        System.out.println("OK");
        System.out.print(Color.RESET);
    }

    private static File makeFileIfExists(String path) throws FileNotFoundException {
        File file = new File(path);
        if (file.exists()) return file;
        throw new FileNotFoundException();
    }

    private static String openFileDialog(final String title, boolean isDirectory, FileNameExtensionFilter filter) {
        JFileChooser chooser = new JFileChooser();
        chooser.setCurrentDirectory(new java.io.File("."));
        chooser.setDialogTitle(title);
        chooser.setFileSelectionMode(isDirectory ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
        if (filter != null) chooser.setFileFilter(filter);
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile().toString();
        } else {
            return null;
        }
    }

    enum Color {
        RESET("\033[0m"),
        GREEN_BOLD("\033[1;32m"),   // GREEN
        BLUE_BOLD("\033[1;34m"),    // BLUE
        MAGENTA_BOLD("\033[1;35m"), // MAGENTA// GREEN
        YELLOW_UNDERLINED("\033[4;33m");// YELLOW
        private final String code;
        Color(String code) {
            this.code = code;
        }
        @Override
        public String toString() {
            return code;
        }
    }
}
