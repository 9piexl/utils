package local.p9x.Util;

import org.apache.commons.io.FilenameUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class FileUtil {
    private static final Pattern ILLEGAL_CHARACTERS = Pattern.compile("[<>:\"/\\\\|?*\\u0000-\\u001F]");
    public static ByteArrayOutputStream zipFiles(List<String> filePaths) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
            byte[] buffer = new byte[1024];
            for (String filePath : filePaths) {
                File file = new File(filePath);
                if (!file.exists() || !file.isFile()) {
                    continue; // skip invalid files
                }
                try (FileInputStream fis = new FileInputStream(file)) {
                    // Add new entry to ZIP
                    ZipEntry entry = new ZipEntry(file.getName());
                    zos.putNextEntry(entry);
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                    zos.closeEntry();
                }
            }
        }
        return outputStream;
    }

    public static ByteArrayOutputStream zipFiles(Map<String, String> filePaths) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(outputStream)) {
            byte[] buffer = new byte[1024];
            for (String fileName : filePaths.keySet()) {
                File file = new File(filePaths.get(fileName));
                if (!file.exists() || !file.isFile()) {
                    continue; // skip invalid files
                }
                try (FileInputStream fis = new FileInputStream(file)) {
                    // Add new entry to ZIP
                    ZipEntry entry = new ZipEntry(fileName);
                    zos.putNextEntry(entry);
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                    zos.closeEntry();
                }
            }
        }
        return outputStream;
    }

    private static final Pattern ILLEGAL_CHAR_PATTERN = Pattern.compile("[^A-Za-z0-9_\\-.]");

    public static String makeFilenameSafe(String filename) {
       /* // Replace all illegal characters with an underscore (or remove them, or use percent encoding)
        String safeFilename = ILLEGAL_CHAR_PATTERN.matcher(filename).replaceAll("_");

        // Use FilenameUtils to handle directory traversal concerns by just getting the base name
        // This is crucial if the original string might contain path separators
        String baseName = FilenameUtils.getName(safeFilename);

        // Ensure the resulting filename is not empty and consider length limits
        if (baseName.isEmpty()) {
            return "default_filename"; // Provide a fallback name
        }*/

        if (filename == null || filename.isEmpty()) {
            return "default_filename";
        }
        String baseName = FilenameUtils.getName(filename);

        // Optionally enforce a length limit
        int maxLength = 255; // Common filesystem limit
        if (baseName.length() > maxLength) {
            baseName = baseName.substring(0, maxLength);
        }
        String safeFilename = ILLEGAL_CHARACTERS.matcher(baseName).replaceAll("_");

        // Optional: Transliterate common special characters (e.g., German umlauts)
        safeFilename = safeFilename.replace("ä", "ae")
                .replace("ö", "oe")
                .replace("ü", "ue")
                .replace("ß", "ss");
        // Add more transliterations as needed

        // Trim leading/trailing spaces and periods, which can cause issues on Windows
        safeFilename = safeFilename.trim();
        if (safeFilename.endsWith(".") || safeFilename.endsWith(" ")) {
            safeFilename = safeFilename.substring(0, safeFilename.length() - 1);
        }
        return safeFilename;
    }

}
