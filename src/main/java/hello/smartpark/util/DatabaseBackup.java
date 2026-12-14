/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Ạdjfj
 */
public class DatabaseBackup {
    private DatabaseBackup() {}
    
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String USER = "root";
    private static final String DB = "smartpark";
    
    public static Path backup(Path directory) throws IOException, InterruptedException {
        return dump(directory, "smartpark_backup_");
    }
    
    public static Path restore(Path source) throws IOException, InterruptedException {
        source = source.toAbsolutePath();
        if (!Files.isRegularFile(source) || !Files.isReadable(source) || Files.size(source) == 0
                || !source.toString().toLowerCase(Locale.ROOT).endsWith(".sql")) {
            throw new IOException("Hãy chọn file .sql có dữ liệu và có thể đọc được.");
        }
        ProcessBuilder command = client("mysql", "mariadb");
        command.command().addAll(List.of("--binary-mode", DB));
        command.redirectInput(source.toFile());
        command.redirectOutput(ProcessBuilder.Redirect.DISCARD);

        // Nếu sao lưu thất bại thì chưa chạy bất kỳ lệnh SQL khôi phục nào.
        Path safety = dump(source.getParent(), "smartpark_before_restore_");
        try {
            run(command);
            return safety;
        } catch (IOException ex) {
            throw new IOException("Khôi phục gặp lỗi. Dữ liệu có thể đã thay đổi một phần."
                    + "\nBản trước khi khôi phục: " + safety + "\n" + ex.getMessage(), ex);
        }
    }
    
    private static Path dump(Path directory, String prefix) throws IOException, InterruptedException {
        if (!Files.isDirectory(directory) || !Files.isWritable(directory)) {
            throw new IOException("Thư mục lưu không tồn tại hoặc không có quyền ghi.");
        }
        ProcessBuilder command = client("mysqldump", "mariadb-dump");
        command.command().addAll(List.of("--single-transaction", "--routines",
                "--events", "--triggers", "--hex-blob", DB));
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        Path target = directory.resolve(prefix + stamp + ".sql");
        Path temp = Files.createTempFile(directory, "smartpark_", ".part");
        try {
            command.redirectOutput(temp.toFile());
            run(command);
            if (Files.size(temp) == 0) throw new IOException("Bản sao lưu rỗng.");
            return Files.move(temp, target);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
    
    private static ProcessBuilder client(String mysql, String maria) throws IOException {
        String dirs = System.getenv().getOrDefault("SMARTPARK_MYSQL_BIN", "")
                + File.pathSeparator + System.getenv().getOrDefault("PATH", "");
        boolean windows = File.separatorChar == '\\';
        if (windows) {
            dirs += ";C:/xampp/mysql/bin;D:/xampp/mysql/bin";
            for (String drive : List.of("C:", "D:")) {
                for (String version : List.of("8.0", "8.4")) {
                    dirs += ";" + drive + "/Program Files/MySQL/MySQL Server " + version + "/bin";
                }
            }
        }
        for (String dir : dirs.split(File.pathSeparator)) {
            if (dir.isBlank()) continue;
            for (String name : List.of(mysql, maria)) {
                File tool = new File(dir.replace("\"", ""), name + (windows ? ".exe" : ""));
                if (tool.isAbsolute() && tool.isFile() && tool.canExecute()) {
                    return new ProcessBuilder(tool.getAbsolutePath(), "--protocol=TCP",
                            "--host=" + HOST, "--port=" + PORT, "--user=" + USER,
                            "--default-character-set=utf8mb4");
                }
            }
        }
        throw new IOException("Không tìm thấy " + mysql + " hoặc " + maria
                + ". Hãy đặt SMARTPARK_MYSQL_BIN trỏ tới thư mục bin rồi mở lại NetBeans.");
    }
    
    private static void run(ProcessBuilder command) throws IOException, InterruptedException {
        Process process = command.start();
        try (var errors = process.getErrorStream()) {
            byte[] message = errors.readNBytes(2048);
            errors.transferTo(java.io.OutputStream.nullOutputStream());
            int code = process.waitFor();
            if (code != 0) {
                throw new IOException("Lỗi công cụ MySQL (" + code + "). "
                        + new String(message, StandardCharsets.UTF_8).strip());
            }
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
