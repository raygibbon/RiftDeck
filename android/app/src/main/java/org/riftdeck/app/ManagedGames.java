package org.riftdeck.app;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

final class ManagedGames {
    interface Progress { void update(long bytes); }
    static final class Game {
        final File wad; final WadInfo info; final String hash;
        Game(File wad, WadInfo info, String hash) { this.wad = wad; this.info = info; this.hash = hash; }
        @Override public String toString() { return info.name + " — " + wad.getName(); }
    }
    private static MessageDigest digest() {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }
    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) out.append(String.format(Locale.ROOT, "%02x", b & 255));
        return out.toString();
    }
    static String hash(File file) throws IOException {
        MessageDigest hash = digest(); byte[] buf = new byte[65536]; int n;
        try (InputStream in = new FileInputStream(file)) { while ((n = in.read(buf)) != -1) hash.update(buf, 0, n); }
        return hex(hash.digest());
    }
    static String safeName(String name) throws IOException {
        if (name == null) throw new IOException("Selected file has no name");
        name = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (name.equals(".") || name.equals("..") || !name.toLowerCase(Locale.ROOT).endsWith(".wad"))
            throw new IOException("Expected a WAD filename");
        if (name.length() > 120) throw new IOException("WAD filename is too long");
        return name;
    }
    static Game importGame(File root, String original, InputStream in, long expected, Progress progress) throws IOException {
        String name = safeName(original);
        if (!root.isDirectory() && !root.mkdirs()) throw new IOException("Cannot create game library");
        File temp = File.createTempFile("import-", ".tmp", root);
        try {
            MessageDigest digest = digest(); long total = 0; int n; byte[] buf = new byte[65536];
            try (FileOutputStream out = new FileOutputStream(temp)) {
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > 0xffffffffL || root.getUsableSpace() < n + 16L * 1024 * 1024)
                        throw new IOException("WAD is too large or storage is full");
                    out.write(buf, 0, n); digest.update(buf, 0, n); progress.update(total);
                }
                out.getFD().sync();
            }
            if (expected >= 0 && expected != total) throw new IOException("Imported size differs from provider size");
            WadInfo info = WadInfo.read(temp);
            String hash = hex(digest.digest());
            if (!hash.equals(hash(temp))) throw new IOException("Imported file checksum verification failed");
            File dir = new File(root, hash);
            if (!dir.isDirectory() && !dir.mkdir()) throw new IOException("Cannot create game directory");
            File target = new File(dir, name);
            if (target.exists()) {
                if (target.length() != total || !hash.equals(hash(target))) throw new IOException("Existing game file differs; not overwritten");
            } else if (!temp.renameTo(target)) throw new IOException("Cannot save imported game");
            return new Game(target, info, hash);
        } finally { if (temp.exists()) temp.delete(); }
    }
    static ArrayList<Game> list(File root) {
        ArrayList<Game> games = new ArrayList<>(); File[] dirs = root.listFiles();
        if (dirs == null) return games;
        Arrays.sort(dirs, Comparator.comparing(File::getName));
        for (File dir : dirs) {
            if (!dir.isDirectory() || !dir.getName().matches("[0-9a-f]{64}")) continue;
            File[] files = dir.listFiles(); if (files == null) continue;
            for (File file : files) if (file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".wad")) {
                try { games.add(new Game(file, WadInfo.read(file), dir.getName())); } catch (IOException ignored) { }
            }
        }
        games.sort(Comparator.comparing(Game::toString));
        return games;
    }
}
