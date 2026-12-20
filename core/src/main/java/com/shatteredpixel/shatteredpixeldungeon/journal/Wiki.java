package com.shatteredpixel.shatteredpixeldungeon.journal;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;

public class Wiki {

	public static final String WIKI_FILE = "wiki.dat";

	private static final String IDS = "ids";
	private static final String TITLES = "titles";
	private static final String BODIES = "bodies";
	private static final String CATEGORIES = "categories";
	private static final String READ = "read";
	private static final String ICONS = "icons";
	private static final String PINNED = "pinned";
	private static final String FOLDERS = "folders";

	public static class Article {
		public final String id;
		public String title;
		public String category;
		public int icon;
		public String body;
		public final boolean custom;

		Article(String id, String title, String category, int icon, String body, boolean custom) {
			this.id = id;
			this.title = title;
			this.category = category;
			this.icon = icon;
			this.body = body;
			this.custom = custom;
		}
	}

	private static final ArrayList<Article> customArticles = new ArrayList<>();
	private static final HashSet<String> readIds = new HashSet<>();
	private static final HashSet<String> pinnedIds = new HashSet<>();
	private static final ArrayList<String> explicitFolders = new ArrayList<>();
	private static boolean loaded = false;

	public static String defaultCategory() {
		String value = text("default_category");
		return value == null || value.trim().isEmpty() ? "General" : value;
	}

	private static String text(String key) {
		String value = Messages.get(Wiki.class, key);
		return Messages.NO_TEXT_FOUND.equals(value) ? null : value;
	}

	private static void load() {
		if (loaded) return;
		loaded = true;
		customArticles.clear();
		readIds.clear();
		pinnedIds.clear();
		explicitFolders.clear();

		Bundle bundle;
		try {
			bundle = FileUtils.bundleFromFile(WIKI_FILE);
		} catch (IOException e) {
			return;
		}

		String[] readArr = bundle.contains(READ) ? bundle.getStringArray(READ) : null;
		if (readArr != null) for (String r : readArr) readIds.add(r);
		String[] pinArr = bundle.contains(PINNED) ? bundle.getStringArray(PINNED) : null;
		if (pinArr != null) for (String p : pinArr) pinnedIds.add(p);

		String[] folderArr = bundle.contains(FOLDERS) ? bundle.getStringArray(FOLDERS) : null;
		if (folderArr != null) for (String f : folderArr) if (f != null && !f.isEmpty() && !explicitFolders.contains(f)) explicitFolders.add(f);

		int[] icons = bundle.contains(ICONS) ? bundle.getIntArray(ICONS) : null;
		String[] cats = bundle.contains(CATEGORIES) ? bundle.getStringArray(CATEGORIES) : null;
		String[] ids = bundle.getStringArray(IDS);
		String[] titles = bundle.getStringArray(TITLES);
		String[] bodies = bundle.getStringArray(BODIES);
		if (ids == null || titles == null || bodies == null) return;

		int n = Math.min(ids.length, Math.min(titles.length, bodies.length));
		for (int i = 0; i < n; i++) {
			String cat = cats != null && i < cats.length && cats[i] != null && !cats[i].trim().isEmpty() ? cats[i] : defaultCategory();
			int icon = icons != null && i < icons.length ? icons[i] : ItemSpriteSheet.INFO_PAGE;
			customArticles.add(new Article(ids[i], titles[i], cat, icon, bodies[i], true));
		}
	}

	public static void save() {
		load();
		int n = customArticles.size();
		String[] ids = new String[n];
		String[] titles = new String[n];
		String[] bodies = new String[n];
		String[] cats = new String[n];
		int[] icons = new int[n];
		for (int i = 0; i < n; i++) {
			Article a = customArticles.get(i);
			cats[i] = a.category;
			icons[i] = a.icon;
			ids[i] = a.id;
			titles[i] = a.title;
			bodies[i] = a.body;
		}

		Bundle bundle = new Bundle();
		bundle.put(IDS, ids);
		bundle.put(TITLES, titles);
		bundle.put(BODIES, bodies);
		bundle.put(CATEGORIES, cats);
		bundle.put(ICONS, icons);
		bundle.put(READ, readIds.toArray(new String[0]));
		bundle.put(PINNED, pinnedIds.toArray(new String[0]));
		bundle.put(FOLDERS, explicitFolders.toArray(new String[0]));

		try {
			FileUtils.bundleToFile(WIKI_FILE, bundle);
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	public static boolean isRead(Article article) {
		load();
		return readIds.contains(article.id);
	}

	public static boolean isPinned(Article article) {
		load();
		return pinnedIds.contains(article.id);
	}

	public static void setPinned(Article article, boolean pinned) {
		load();
		boolean changed = pinned ? pinnedIds.add(article.id) : pinnedIds.remove(article.id);
		if (changed) save();
	}

	public static String pinnedLabel() {
		String value = text("pinned");
		return value == null || value.trim().isEmpty() ? "Pinned" : value;
	}

	public static ArrayList<String> categoryNames() {
		return allFolders();
	}

	public static LinkedHashMap<String, int[]> categoryCounts() {
		LinkedHashMap<String, int[]> out = new LinkedHashMap<>();
		for (Article a : articles()) {
			int[] c = out.get(a.category);
			if (c == null) {
				c = new int[2];
				out.put(a.category, c);
			}
			c[0]++;
			if (a.custom) c[1]++;
		}
		return out;
	}

	public static int renameCategory(String from, String to) {
		load();
		String target = to == null || to.trim().isEmpty() ? defaultCategory() : to.trim();
		int n = 0;
		for (Article a : customArticles) {
			if (Folders.within(a.category, from)) {
				a.category = Folders.rebase(a.category, from, target);
				n++;
			}
		}
		ArrayList<String> next = new ArrayList<>();
		for (String f : explicitFolders) {
			String r = Folders.rebase(f, from, target);
			if (!next.contains(r)) next.add(r);
		}
		explicitFolders.clear();
		explicitFolders.addAll(next);
		if (n > 0 || !next.isEmpty()) save();
		return n;
	}

	public static ArrayList<String> allFolders() {
		load();
		ArrayList<String> cats = new ArrayList<>();
		for (Article a : articles()) cats.add(a.category);
		return Folders.closure(explicitFolders, cats);
	}

	public static int countIn(String folder, boolean recursive) {
		int c = 0;
		for (Article a : articles()) {
			if (recursive ? Folders.within(a.category, folder) : a.category.equals(folder)) c++;
		}
		return c;
	}

	public static ArrayList<Article> articlesIn(String folder) {
		ArrayList<Article> out = new ArrayList<>();
		for (Article a : articles()) if (a.category.equals(folder)) out.add(a);
		return out;
	}

	public static final Folders.Host HOST = new Folders.Host() {
		@Override
		public ArrayList<String> allFolders() {
			return Wiki.allFolders();
		}

		@Override
		public void addFolder(String path) {
			load();
			if (path == null || path.isEmpty() || Folders.exists(explicitFolders, path)) return;
			explicitFolders.add(path);
			save();
		}

		@Override
		public void renameFolder(String from, String to) {
			if (lockedFolder(from)) return;
			renameCategory(from, to);
		}

		@Override
		public void deleteFolder(String path) {
			load();
			if (path.isEmpty() || lockedFolder(path)) return;
			String up = Folders.parent(path);
			String dest = up.isEmpty() ? defaultCategory() : up;
			for (Article a : customArticles) {
				if (Folders.within(a.category, path)) a.category = Folders.rebase(a.category, path, dest);
			}
			ArrayList<String> next = new ArrayList<>();
			for (String f : explicitFolders) {
				if (f.equals(path)) continue;
				String r = Folders.rebase(f, path, up);
				if (!r.isEmpty() && !next.contains(r)) next.add(r);
			}
			explicitFolders.clear();
			explicitFolders.addAll(next);
			save();
		}

		@Override
		public boolean readOnly() {
			return false;
		}

		@Override
		public boolean lockedFolder(String path) {
			load();
			for (Article a : articles()) {
				if (!a.custom && Folders.within(a.category, path)) return true;
			}
			return false;
		}
	};

	public static void markRead(Article article) {
		load();
		if (readIds.add(article.id)) save();
	}

	public static Article add(String title, String category, int icon, String body) {
		load();
		Article a = new Article("custom_" + System.currentTimeMillis() + "_" + customArticles.size(),
				title, category == null || category.trim().isEmpty() ? defaultCategory() : category.trim(), icon, body, true);
		customArticles.add(a);
		readIds.add(a.id);
		save();
		return a;
	}

	public static void update(Article article, String title, String category, Integer icon, String body) {
		if (article == null || !article.custom) return;
		if (title != null) article.title = title;
		if (category != null) article.category = category.trim().isEmpty() ? defaultCategory() : category.trim();
		if (icon != null) article.icon = icon;
		if (body != null) article.body = body;
		save();
	}

	public static LinkedHashMap<String, ArrayList<Article>> grouped(String query) {
		LinkedHashMap<String, ArrayList<Article>> map = new LinkedHashMap<>();
		ArrayList<Article> found = search(query);
		ArrayList<Article> pinned = new ArrayList<>();
		for (Article a : found) {
			if (isPinned(a)) pinned.add(a);
		}
		if (!pinned.isEmpty()) map.put(pinnedLabel(), pinned);
		for (Article a : found) {
			ArrayList<Article> list = map.get(a.category);
			if (list == null) {
				list = new ArrayList<>();
				map.put(a.category, list);
			}
			list.add(a);
		}
		return map;
	}

	public static void remove(Article article) {
		load();
		if (article != null && customArticles.remove(article)) save();
	}

	private static TreeMap<String, Integer> spriteNames = null;

	public static TreeMap<String, Integer> spriteNames() {
		if (spriteNames != null) return spriteNames;
		TreeMap<String, Integer> map = new TreeMap<>();
		try {
			for (Field f : ItemSpriteSheet.class.getFields()) {
				int mod = f.getModifiers();
				if (f.getType() != int.class || !Modifier.isStatic(mod) || !Modifier.isFinal(mod)) continue;
				String name = f.getName();
				if (name.equals("SIZE") || name.equals("WIDTH")) continue;
				int value = f.getInt(null);
				if (value < 0 || ItemSpriteSheet.film.get(value) == null) continue;
				map.put(name, value);
			}
		} catch (Exception e) {
		}
		spriteNames = map;
		return map;
	}

	public static int spriteByName(String name) {
		if (name == null) return ItemSpriteSheet.INFO_PAGE;
		Integer v = spriteNames().get(name.trim().toUpperCase(Locale.ENGLISH));
		return v == null ? ItemSpriteSheet.INFO_PAGE : v;
	}

	public static ArrayList<Article> articles() {
		load();
		ArrayList<Article> out = new ArrayList<>();

		String list = text("articles");
		if (list != null) {
			for (String raw : list.split(",")) {
				String id = raw.trim().toLowerCase(Locale.ENGLISH);
				if (id.isEmpty()) continue;
				String title = text(id + "_title");
				String body = text(id + "_body");
				if (title == null && body == null) continue;
				String cat = text(id + "_category");
				String iconName = text(id + "_icon");
				int icon = iconName == null ? ItemSpriteSheet.INFO_PAGE : spriteByName(iconName);
				out.add(new Article(id, title == null ? id : title, cat == null ? defaultCategory() : cat, icon, body == null ? "" : body, false));
			}
		}

		out.addAll(customArticles);
		return out;
	}

	public static ArrayList<Article> search(String query) {
		ArrayList<Article> all = articles();
		if (query == null || query.trim().isEmpty()) return all;

		String[] words = query.trim().toLowerCase(Locale.ENGLISH).split("\\s+");
		ArrayList<Article> out = new ArrayList<>();
		for (Article article : all) {
			String haystack = (article.title + " " + article.category + " " + article.body).toLowerCase(Locale.ENGLISH);
			boolean ok = true;
			for (String word : words) {
				if (!haystack.contains(word)) {
					ok = false;
					break;
				}
			}
			if (ok) out.add(article);
		}
		return out;
	}
}
