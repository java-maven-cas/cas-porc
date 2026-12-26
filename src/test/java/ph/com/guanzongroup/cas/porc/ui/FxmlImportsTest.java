package ph.com.guanzongroup.cas.porc.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/**
 * Every screen's FXML names real classes in its imports and imports every
 * element it uses. A broken import only shows when the screen is opened
 * ("Unable to open Return - New", 2026-12-26: ten empty imports), so it is
 * checked here at build time, without JavaFX running.
 */
public class FxmlImportsTest {

    private static final Pattern IMPORT = Pattern.compile("<\\?import\\s*([^?]*?)\\s*\\?>");
    private static final Pattern ELEMENT = Pattern.compile("<([A-Z][A-Za-z0-9_]*)[\\s>/]");

    @Test
    public void everyFxmlImportNamesAClassAndEveryElementIsImported() throws IOException {
        List<Path> laFiles;
        try (Stream<Path> loWalk = Files.walk(Paths.get("src", "main", "resources"))) {
            laFiles = loWalk.filter(p -> p.toString().endsWith(".fxml")).collect(Collectors.toList());
        }
        assertFalse("No FXML files found under src/main/resources", laFiles.isEmpty());

        List<String> laProblems = new ArrayList<>();
        for (Path loFile : laFiles) {
            laProblems.addAll(check(loFile.getFileName().toString(),
                    new String(Files.readAllBytes(loFile), StandardCharsets.UTF_8)));
        }
        assertTrue(String.join("\n", laProblems), laProblems.isEmpty());
    }

    @Test
    public void anEmptyImportIsReported() {
        List<String> laProblems = check("x.fxml", "<?import ?><?import javafx.scene.layout.Region?><Region/>");
        assertTrue(laProblems.toString(), laProblems.size() == 1 && laProblems.get(0).contains("empty"));
    }

    @Test
    public void aDamagedImportIsReported() {
        //the form found in the PO Return screens on 2026-12-26
        List<String> laProblems = check("x.fxml", "<?import ><?import ><?import javafx.scene.layout.Region?><Region/>");
        assertTrue(laProblems.toString(), laProblems.size() == 1 && laProblems.get(0).contains("2 badly formed"));
    }

    @Test
    public void anElementWithoutImportIsReported() {
        List<String> laProblems = check("x.fxml", "<?import javafx.scene.layout.Region?><TabPane><Region/></TabPane>");
        assertTrue(laProblems.toString(), laProblems.size() == 1 && laProblems.get(0).contains("TabPane"));
    }

    static List<String> check(String fsName, String fsText) {
        List<String> laProblems = new ArrayList<>();
        Set<String> laSimple = new HashSet<>();
        List<String> laPackages = new ArrayList<>();
        ClassLoader loLoader = FxmlImportsTest.class.getClassLoader();

        //a damaged line such as "<?import >" (no class, no closing "?>") matches no import
        int lnImports = 0;
        Matcher loImport = IMPORT.matcher(fsText);
        while (loImport.find()) {
            lnImports++;
            String lsName = loImport.group(1);
            if (lsName.isEmpty()) {
                laProblems.add(fsName + ": empty <?import?>");
            } else if (lsName.endsWith(".*")) {
                laPackages.add(lsName.substring(0, lsName.length() - 1));
            } else if (!loads(lsName, loLoader)) {
                laProblems.add(fsName + ": import " + lsName + " is not a class");
            } else {
                laSimple.add(lsName.substring(lsName.lastIndexOf('.') + 1));
            }
        }

        int lnWritten = fsText.split("<\\?import", -1).length - 1;
        if (lnWritten != lnImports) {
            laProblems.add(fsName + ": " + (lnWritten - lnImports) + " badly formed <?import> line(s)");
        }

        Set<String> laReported = new HashSet<>();
        Matcher loElement = ELEMENT.matcher(fsText);
        while (loElement.find()) {
            String lsTag = loElement.group(1);
            if (laSimple.contains(lsTag) || laReported.contains(lsTag)) {
                continue;
            }
            boolean lbFound = false;
            for (String lsPackage : laPackages) {
                if (loads(lsPackage + lsTag, loLoader)) {
                    lbFound = true;
                    break;
                }
            }
            if (!lbFound) {
                laReported.add(lsTag);
                laProblems.add(fsName + ": <" + lsTag + "> is used but not imported");
            }
        }
        return laProblems;
    }

    private static boolean loads(String fsClass, ClassLoader foLoader) {
        try {
            Class.forName(fsClass, false, foLoader);
            return true;
        } catch (ClassNotFoundException | LinkageError ex) {
            return false;
        }
    }
}
