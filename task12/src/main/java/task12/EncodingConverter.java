package task12;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class EncodingConverter {
    public static boolean convertToUtf8(Path source, Path target, Charset sourceCharset) throws IOException {
        if (source == null || target == null || sourceCharset == null) {
            return false;
        }

        Path temporaryFile = Files.createTempFile(
                target.toAbsolutePath().getParent(), "conversion", ".tmp"
        );

        try {
            try (BufferedReader reader = Files.newBufferedReader(source, sourceCharset);
                 BufferedWriter writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {

                char[] buffer = new char[8192];
                int count;

                while ((count = reader.read(buffer)) != -1) {
                    writer.write(buffer, 0, count);
                }
            } catch (NoSuchFileException | MalformedInputException e) {
                return false;
            }

            Files.move(temporaryFile, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    public static void main(String[] args) throws IOException {
        Charset win1251 = Charset.forName("Windows-1251");
        Path src = Path.of("legacy_1251.txt");
        Path dst = Path.of("converted_utf8.txt");
        Path badDst = Path.of("should_not_exist.txt");

        try {
            Files.writeString(src, "Привет, Java 21!", win1251);
            boolean ok = convertToUtf8(src, dst, win1251);
            System.out.println("Успешно: " + ok + (ok ? ", текст: " +
                    Files.readString(dst, StandardCharsets.UTF_8) : ""));

            boolean failed = convertToUtf8(src, badDst, StandardCharsets.UTF_8);
            System.out.println("Битая кодировка -> false: " + failed +
                    ", файл создан: " + Files.exists(badDst));
        } finally {
            Files.deleteIfExists(src);
            Files.deleteIfExists(dst);
            Files.deleteIfExists(badDst);
        }
    }
}
