package com.shatteredpixel.shatteredpixeldungeon.items;

import com.badlogic.gdx.utils.Base64Coder;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ConstellationInfusion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNotebookList;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNotebookMenu;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;

public class Notebook extends Item implements Folders.Host {

    public static final String AC_NOTES = "NOTES";
    public static final String AC_LIST = "LIST_NOTES";

    public static final int MAX_LEN = 100000000;

    {
        image = ItemSpriteSheet.MASTERY;
        defaultAction = AC_LIST;
        stackable = false;
    }

    public static class Note implements Bundlable {
        public String title = "";
        public String text = "";
        public String author = "";
        public long time = 0L;
        public String cipher = "";
        public String folder = "";

        public boolean encrypted() {
            return cipher != null && !cipher.isEmpty();
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put("title", title);
            bundle.put("text", text);
            bundle.put("author", author);
            bundle.put("time", Long.toString(time));
            bundle.put("cipher", cipher);
            bundle.put("folder", folder);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            title = bundle.getString("title");
            text = bundle.getString("text");
            author = bundle.getString("author");
            try {
                time = Long.parseLong(bundle.getString("time"));
            } catch (Exception e) {
                time = 0L;
            }
            cipher = bundle.getString("cipher");
            folder = bundle.contains("folder") ? bundle.getString("folder") : "";
        }
    }

    public ArrayList<Note> notes = new ArrayList<>();
    public ArrayList<String> folders = new ArrayList<>();
    public boolean locked = false;
    public boolean signed = false;
    public String signer = "";
    public long signTime = 0L;
    private String vault = "";
    private transient String pass = null;
    private transient boolean open = true;

    public void sign(String name) {
        signed = true;
        signer = name;
        signTime = System.currentTimeMillis();
    }

    public boolean isOpen() {
        return !locked || open;
    }

    public boolean unlock(String password) {
        if (!locked) return true;
        String plain = NotebookEncryption.decrypt(vault, password);
        if (plain == null) return false;
        notes = parse(plain, folders = new ArrayList<>());
        pass = password;
        open = true;
        return true;
    }

    public void lock(String password) {
        locked = true;
        pass = password;
        open = true;
    }

    public void removeLock() {
        locked = false;
        vault = "";
        pass = null;
        open = true;
    }

    public void closeSession() {
        if (!locked || !open) return;
        vault = NotebookEncryption.encrypt(serialize(notes, folders), pass == null ? "" : pass);
        notes = new ArrayList<>();
        folders = new ArrayList<>();
        pass = null;
        open = false;
    }

    private static String b64(String s) {
        return new String(Base64Coder.encode(s.getBytes(StandardCharsets.UTF_8)));
    }

    private static String unb64(String s) {
        return new String(Base64Coder.decode(s), StandardCharsets.UTF_8);
    }

    private static String serialize(ArrayList<Note> list, ArrayList<String> dirs) {
        StringBuilder sb = new StringBuilder();
        for (String d : dirs) {
            if (sb.length() > 0) sb.append(';');
            sb.append('#').append(b64(d));
        }
        for (Note n : list) {
            if (sb.length() > 0) sb.append(';');
            sb.append(b64(n.title)).append(',').append(b64(n.text)).append(',').append(b64(n.author))
                    .append(',').append(b64(Long.toString(n.time))).append(',').append(b64(n.cipher))
                    .append(',').append(b64(n.folder == null ? "" : n.folder));
        }
        return sb.toString();
    }

    private static ArrayList<Note> parse(String data, ArrayList<String> dirs) {
        ArrayList<Note> list = new ArrayList<>();
        if (data == null || data.isEmpty()) return list;
        for (String row : data.split(";")) {
            if (row.startsWith("#")) {
                dirs.add(unb64(row.substring(1)));
                continue;
            }
            String[] f = row.split(",", -1);
            if (f.length < 5) continue;
            Note n = new Note();
            n.title = unb64(f[0]);
            n.text = unb64(f[1]);
            n.author = unb64(f[2]);
            try {
                n.time = Long.parseLong(unb64(f[3]));
            } catch (Exception e) {
                n.time = 0L;
            }
            n.cipher = unb64(f[4]);
            n.folder = f.length > 5 ? unb64(f[5]) : "";
            list.add(n);
        }
        return list;
    }

    @Override
    public ArrayList<String> allFolders() {
        ArrayList<String> used = new ArrayList<>();
        for (Note n : notes) if (n.folder != null && !n.folder.isEmpty()) used.add(n.folder);
        return Folders.closure(folders, used);
    }

    @Override
    public void addFolder(String path) {
        if (signed || path == null || path.isEmpty() || Folders.exists(folders, path)) return;
        folders.add(path);
    }

    @Override
    public void renameFolder(String from, String to) {
        if (signed) return;
        ArrayList<String> next = new ArrayList<>();
        for (String d : folders) {
            String r = Folders.rebase(d, from, to);
            if (!next.contains(r)) next.add(r);
        }
        if (!next.contains(to) && !to.isEmpty()) next.add(to);
        folders = next;
        for (Note n : notes) n.folder = Folders.rebase(n.folder, from, to);
    }

    @Override
    public void deleteFolder(String path) {
        if (signed || path.isEmpty()) return;
        String up = Folders.parent(path);
        ArrayList<String> next = new ArrayList<>();
        for (String d : folders) {
            if (d.equals(path)) continue;
            String r = Folders.rebase(d, path, up);
            if (!next.contains(r)) next.add(r);
        }
        folders = next;
        for (Note n : notes) n.folder = Folders.rebase(n.folder, path, up);
    }

    @Override
    public boolean readOnly() {
        return signed;
    }

    @Override
    public boolean lockedFolder(String path) {
        return false;
    }

    public int countIn(String folder) {
        int c = 0;
        for (Note n : notes) if (Folders.within(n.folder, folder)) c++;
        return c;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_NOTES);
        actions.add(AC_LIST);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_NOTES)) {
            requireOpen(new Runnable() {
                @Override
                public void run() {
                    GameScene.show(new WndNotebookMenu(Notebook.this));
                }
            });
        } else if (action.equals(AC_LIST)) {
            requireOpen(new Runnable() {
                @Override
                public void run() {
                    GameScene.show(new WndNotebookList(Notebook.this));
                }
            });
        }
    }

    public void requireOpen(final Runnable then) {
        if (isOpen()) {
            then.run();
            return;
        }
        GameScene.show(new WndTextInput(Messages.get(Notebook.class, "unlock_title"),
                Messages.get(Notebook.class, "unlock_body"), "", 200, false,
                Messages.get(Notebook.class, "unlock"), Messages.get(Notebook.class, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                if (unlock(text)) {
                    then.run();
                } else {
                    GLog.w(Messages.get(Notebook.class, "wrong_pass"));
                }
            }
        });
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public BigInteger value() {
        return BigInteger.ZERO;
    }

    @Override
    public String info() {
        String info = super.info();
        if (signed) {
            info += Messages.get(this, "signed_info", signer);
        }
        if (locked) {
            info += Messages.get(this, "locked_info");
        }
        if (isOpen()) {
            info += Messages.get(this, "count", notes.size());
        }
        return info;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("locked", locked);
        bundle.put("signed", signed);
        bundle.put("signer", signer);
        bundle.put("signtime", Long.toString(signTime));
        if (locked) {
            if (open && pass != null) vault = NotebookEncryption.encrypt(serialize(notes, folders), pass);
            bundle.put("vault", vault);
        } else {
            bundle.put("notes", notes);
            bundle.put("folders", folders.toArray(new String[0]));
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        locked = bundle.getBoolean("locked");
        signed = bundle.getBoolean("signed");
        signer = bundle.contains("signer") ? bundle.getString("signer") : "";
        try {
            signTime = Long.parseLong(bundle.getString("signtime"));
        } catch (Exception e) {
            signTime = 0L;
        }
        notes = new ArrayList<>();
        if (locked) {
            vault = bundle.getString("vault");
            open = false;
            pass = null;
        } else {
            Collection<Bundlable> loaded = bundle.getCollection("notes");
            for (Bundlable o : loaded) if (o instanceof Note) notes.add((Note) o);
            folders = new ArrayList<>();
            if (bundle.contains("folders")) {
                String[] arr = bundle.getStringArray("folders");
                if (arr != null) for (String d : arr) folders.add(d);
            }
            open = true;
        }
    }

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

        private static final int OUT_QUANTITY = 1;

        {
            inputs =  new Class[]{ScrollOfUpgrade.class, Stylus.class};
            inQuantity = new int[]{1, 1};

            cost = 150;

            output = Notebook.class;
            outQuantity = OUT_QUANTITY;
        }

    }
}
