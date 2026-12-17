package com.quocnam.client.majestica;

import org.apache.commons.codec.digest.DigestUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

final class MajesticaAssets {
    private static final String INPUT_HASH = "ee0ba3556e197cdfa1354363c59d58774dd465f453606e585e91907ed049573ae9cd3b82951cc32b56439dc125ef3a80efe6f98fb487d08d81b316028efcbb36";
    private static final String CACHE_HASH = "c222374cfae3e3907d4ea5fcd1707b55ccba3f44646372ca52e9a4074a8e7e8e1e6af06807230d8a2d3b5d9cb61a981b355b51a5b0487514d725d91f37c2303e";
    private static final long INPUT_SIZE = 2097738;
    private record Weapon(String model, String texture) {}
    private static final List<Weapon> WEAPONS = List.of(
            new Weapon("aquantic_sacred_blade", "aquantic_sacret_blade"),
            new Weapon("sabre", "sabre"),
            new Weapon("soul_devourer", "soul_collector"),
            new Weapon("yoru", "yoru"));

    static boolean validCache(Path path) {
        try {
            return Files.isRegularFile(path) && Files.size(path) < INPUT_SIZE && hash(path).equals(CACHE_HASH);
        } catch (IOException ignored) {
            return false;
        }
    }

    static Path findArchive(Path directory) throws IOException {
        Files.createDirectories(directory);
        boolean wrongVersion = false;
        try (var files = Files.newDirectoryStream(directory)) {
            for (Path file : files) {
                String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
                if (!name.endsWith(".zip") || !Files.isRegularFile(file)) continue;
                if (Files.size(file) == INPUT_SIZE && INPUT_HASH.equals(hash(file))) return file;
                if (name.contains("majestica")) {
                    try (var zip = new ZipFile(file.toFile())) {
                        wrongVersion |= zip.getEntry("pack.mcmeta") != null;
                    } catch (ZipException ignored) {
                        // A browser may still be writing the ZIP.
                    }
                }
            }
        }
        if (wrongVersion) throw new IOException("Expected Blades of Majestica 2.0.1 (xofWliUw)");
        return null;
    }

    static void install(Path archive, Path cache) throws IOException {
        Files.createDirectories(cache.getParent());
        Path temp = Files.createTempFile(cache.getParent(), "majestica-", ".tmp");
        try {
            try (var source = new ZipFile(archive.toFile());
                 var out = new ZipOutputStream(Files.newOutputStream(temp))) {
                write(out, "pack.mcmeta", "{\"pack\":{\"description\":\"Blades of Majestica\",\"min_format\":[97,1],\"max_format\":[97,1]}}".getBytes(StandardCharsets.UTF_8));
                for (var weapon : WEAPONS) {
                    String model = "models/item/" + weapon.model + ".json";
                    String texture = "textures/item/" + weapon.texture + ".png";
                    String original = new String(read(source, model), StandardCharsets.UTF_8);
                    String patched = original.replace("\"item/" + weapon.texture + "\"", "\"quocnamssandbox:item/" + weapon.texture + "\"");
                    write(out, "assets/quocnamssandbox/" + model, patched.getBytes(StandardCharsets.UTF_8));
                    write(out, "assets/quocnamssandbox/" + texture, read(source, texture));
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

    private static String hash(Path file) throws IOException {
        try (var input = Files.newInputStream(file)) {
            return DigestUtils.sha512Hex(input);
        }
    }
}
