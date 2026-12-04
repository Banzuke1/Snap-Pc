package com.winlator.cmod.container;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;

import com.winlator.cmod.core.GameExeFinder;
import com.winlator.cmod.xenvironment.ImageFs;

import java.io.File;
import java.util.ArrayList;

public class GameAdder {
    public static String add(Context ctx, Uri tree) {
        String[] p = DocumentsContract.getTreeDocumentId(tree).split(":", 2);
        File root = p[0].equals("primary") ? Environment.getExternalStorageDirectory() : new File("/storage/" + p[0]);
        File dir = p.length > 1 ? new File(root, p[1]) : root;
        ArrayList<File> exes = GameExeFinder.find(dir);
        if (exes.isEmpty()) return "Nincs jatek-exe a mappaban (telepitos csomag?)";
        ArrayList<Container> list = new ContainerManager(ctx).getContainers();
        if (list.isEmpty()) return "Nincs kontener";
        File sc = GameShortcutWriter.create(list.get(0), ImageFs.find(ctx).wineprefix, exes.get(0), dir.getName());
        if (sc == null) return "A mappa nincs a kontener meghajtoi alatt: " + dir.getPath();
        return "Hozzaadva: " + exes.get(0).getName();
    }
}
