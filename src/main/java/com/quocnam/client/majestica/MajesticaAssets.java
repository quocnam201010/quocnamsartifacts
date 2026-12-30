package com.quocnam.client.majestica;

import com.quocnam.Config;
import com.quocnam.QuocnamsArtifacts;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardWatchEventKinds;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

final class MajesticaAssets {
    private static final String INPUT_HASH = "ee0ba3556e197cdfa1354363c59d58774dd465f453606e585e91907ed049573ae9cd3b82951cc32b56439dc125ef3a80efe6f98fb487d08d81b316028efcbb36";
    private static final String CACHE_HASH = "bb1730196eefe7f040dfbc2fad1cf9f317206eba6646871999596cf2ee965a14e8830d2d7e711dade52cb50a377fe882851854a5bea424c09986165ef0d85016";
    private static final long INPUT_SIZE = 2097738;
    private record Weapon(String model, String texture) {}
    private static final List<Weapon> WEAPONS = List.of(
            new Weapon("aquantic_sacred_blade", "aquantic_sacret_blade"),
            new Weapon("sabre", "sabre"),
            new Weapon("soul_devourer", "soul_collector"),
            new Weapon("yoru", "yoru"),
            new Weapon("wakizashi", "wakizashi"),
            new Weapon("excalibur", "excalibur_ani"),
            new Weapon("katana", "katana"));

    static boolean validCache(Path path) {
        try {
            if (!Files.isRegularFile(path) || Files.size(path) >= INPUT_SIZE) {
                return false;
            }
            if (!Config.VERIFY_CACHED_PACK.getAsBoolean()) {

                QuocnamsArtifacts.LOGGER.info("VERIFY_CACHED_PACK is disabled.");
                return true;
            }
            String actualHash = hash(path);
            QuocnamsArtifacts.LOGGER.info("Verifying Majestica pack {}", path);
            QuocnamsArtifacts.LOGGER.info("SHA-512 = {}", actualHash);
            return actualHash.equals(CACHE_HASH);
        } catch (IOException ignored) {
            return false;
        }
    }

    static Path awaitArchive(Path directory) throws IOException, InterruptedException {
        Files.createDirectories(directory);
        try (var watcher = directory.getFileSystem().newWatchService()) {
            while (true) {
                directory.register(watcher, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY);
                Path archive = scanDirectory(directory);
                while (archive == null) {
                    var key = watcher.take();
                    Thread.sleep(250); // Coalesce notifications from a browser writing a download.
                    var changed = new LinkedHashSet<Path>();
                    boolean overflow = false;
                    for (var event : key.pollEvents()) {
                        if (event.kind() == StandardWatchEventKinds.OVERFLOW) {
                            overflow = true;
                        } else {
                            changed.add(directory.resolve((Path) event.context()));
                        }
                    }
                    if (!key.reset()) {
                        Files.createDirectories(directory);
                        break;
                    }
                    archive = overflow ? scanDirectory(directory) : findArchive(changed);
                }
                if (archive != null) return archive;
            }
        } catch (UnsupportedOperationException unsupported) {
            Path archive;
            while ((archive = scanDirectory(directory)) == null) Thread.sleep(5000);
            return archive;
        }
    }

    private static Path scanDirectory(Path directory) throws IOException {
        try (var files = Files.newDirectoryStream(directory)) {
            return findArchive(files);
        }
    }

    private static Path findArchive(Iterable<Path> files) throws IOException {
        for (Path file : files) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            try {
                String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
                if (!name.endsWith(".zip") || !Files.isRegularFile(file)) continue;
                if (Files.size(file) == INPUT_SIZE && INPUT_HASH.equals(hash(file))) return file;
            } catch (NoSuchFileException ignored) {
                // The download was renamed or removed before this event was processed.
            }
        }
        return null;
    }

    static void install(Path archive, Path cache) throws IOException {
        Files.createDirectories(cache.getParent());
        Path temp = Files.createTempFile(cache.getParent(), "majestica-", ".tmp");
        try {
            if (Files.size(archive) != INPUT_SIZE || !INPUT_HASH.equals(hash(archive))) {
                throw new IOException("Blades of Majestica input failed integrity check");
            }
            try (var source = new ZipFile(archive.toFile());
                 var out = new ZipOutputStream(Files.newOutputStream(temp))) {
                write(out, "pack.mcmeta", "{\"pack\":{\"description\":\"Blades of Majestica\",\"min_format\":[97,1],\"max_format\":[97,1]}}".getBytes(StandardCharsets.UTF_8));
                for (var weapon : WEAPONS) {
                    String model = "models/item/" + weapon.model + ".json";
                    String texture = "textures/item/" + weapon.texture + ".png";
                    String original = new String(read(source, model), StandardCharsets.UTF_8);
                    String patched = original.replace("\"item/" + weapon.texture + "\"", "\"quocnamsartifacts:item/" + weapon.texture + "\"");
                    write(out, "assets/quocnamsartifacts/" + model, patched.getBytes(StandardCharsets.UTF_8));
                    write(out, "assets/quocnamsartifacts/" + texture, read(source, texture));
                }
            }
            if (!validCache(temp)) throw new IOException("Generated weapon pack failed integrity check");
            Files.move(temp, cache, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static byte[] read(ZipFile source, String path) throws IOException {
        var entry = source.getEntry("assets/minecraft/" + path);
        if (entry == null || entry.getSize() < 0 || entry.getSize() > INPUT_SIZE) throw new IOException("Invalid entry " + path);
        try (var input = source.getInputStream(entry)) {
            return input.readNBytes((int) entry.getSize());
        }
    }

    // Fixed timestamps and uncompressed entries make the generated pack reproducible.
    private static void write(ZipOutputStream out, String name, byte[] contents) throws IOException {
        var entry = new ZipEntry(name);
        var crc = new CRC32();
        crc.update(contents);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(contents.length);
        entry.setCrc(crc.getValue());
        entry.setTimeLocal(LocalDateTime.of(2000, 1, 2, 0, 0));
        out.putNextEntry(entry);
        out.write(contents);
        out.closeEntry();
    }

    static String hash(Path file) throws IOException {
        try (var input = Files.newInputStream(file)) {
            return DigestUtils.sha512Hex(input);
        }
    }
}
