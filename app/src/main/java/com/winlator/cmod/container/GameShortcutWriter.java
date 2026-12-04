package com.winlator.cmod.container;

import com.winlator.cmod.core.StringUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;

public class GameShortcutWriter {
    public static File create(Container container, String winePrefix, File exe, String name) {
        String dos = toDosPath(container.getDrives(), exe.getAbsolutePath());
        if (dos == null) return null;
        File dir = container.getDesktopDir();
        dir.mkdirs();
        File out = new File(dir, name.replaceAll("[\\\\/:*?\"<>|]", "_") + ".desktop");
        try (PrintWriter pw = new PrintWriter(new FileOutputStream(out))) {
            pw.write("[Desktop Entry]\n");
            pw.write("Name=" + name + "\n");
            pw.write("Exec=env WINEPREFIX=\"" + winePrefix + "\" wine " + StringUtils.escapeDOSPath(dos) + "\n");
            pw.write("Type=Application\n");
            pw.write("StartupNotify=true\n");
            pw.write("\n[Extra Data]\n");
            pw.write("container_id:" + container.id + "\n");
        } catch (Exception e) {
            return null;
        }
        return out;
    }

    private static String toDosPath(String drives, String path) {
        String bestLetter = null;
        String bestRoot = "";
        for (String d : drives.split("(?=[A-Z]:/)")) {
            if (d.length() < 4) continue;
            String root = d.substring(2);
            boolean match = path.startsWith(root) && (path.length() == root.length() || path.charAt(root.length()) == '/');
            if (match && root.length() > bestRoot.length()) {
                bestRoot = root;
                bestLetter = d.substring(0, 2);
            }
        }
        if (bestLetter == null) return null;
        return bestLetter + path.substring(bestRoot.length()).replace('/', '\\');
    }
}
