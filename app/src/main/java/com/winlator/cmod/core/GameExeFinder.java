package com.winlator.cmod.core;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class GameExeFinder {
    private static final String[] SKIP_NAMES = {"unins", "setup", "install", "vcredist", "vc_redist", "dxsetup", "dxwebsetup", "dotnet", "crash", "redist", "oalinst", "physx", "updater", "helper"};
    private static final String[] SKIP_DIRS = {"redist", "_commonredist", "directx", "vcredist", "__installer"};

    public static ArrayList<File> find(File root) {
        ArrayList<File> found = new ArrayList<>();
        collect(root, 0, found);
        final String key = clean(root.getName());
        Collections.sort(found, (a, b) -> Long.compare(score(b, key), score(a, key)));
        return found;
    }

    private static void collect(File dir, int depth, ArrayList<File> out) {
        File[] files = dir.listFiles();
        if (files == null || depth > 4) return;
        for (File f : files) {
            String n = f.getName().toLowerCase(Locale.ROOT);
            if (f.isDirectory()) {
                if (!isSkipped(n, SKIP_DIRS)) collect(f, depth + 1, out);
            } else if (n.endsWith(".exe") && !isSkipped(n, SKIP_NAMES)) {
                out.add(f);
            }
        }
    }

    private static boolean isSkipped(String name, String[] list) {
        for (String s : list) if (name.contains(s)) return true;
        return false;
    }

    private static String clean(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static long score(File f, String key) {
        String n = clean(f.getName().replace(".exe", ""));
        long s = f.length();
        if (!key.isEmpty() && !n.isEmpty() && (key.contains(n) || n.contains(key))) s += 1000000000L;
        return s;
    }
}
