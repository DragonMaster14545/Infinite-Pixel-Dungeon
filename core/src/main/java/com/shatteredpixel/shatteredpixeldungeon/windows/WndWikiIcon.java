package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.journal.Wiki;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class WndWikiIcon extends Window {

	public interface Callback {
		void onPick(int sprite);
	}

	private static final int WIDTH = 124;
	private static final int BTN_H = 16;
	private static final int GAP = 2;

	private static final int PAGE_SIZE = 96;
	private static final int MIN_GROUP = 4;
	private static final String OTHER = "OTHER";

	private static String filter = "";
	private static String category = "";
	private static int page = 0;
	private static TreeMap<String, Integer> groupCounts = null;

	private final Callback callback;

	private static void showWindow(Window window) {
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show(window);
		} else {
			ShatteredPixelDungeon.scene().addToFront(window);
		}
	}

	private static TreeMap<String, Integer> groups() {
		if (groupCounts != null) return groupCounts;
		TreeMap<String, Integer> raw = new TreeMap<>();
		for (String name : Wiki.spriteNames().keySet()) {
			String p = prefix(name);
			Integer c = raw.get(p);
			raw.put(p, c == null ? 1 : c + 1);
		}
		TreeMap<String, Integer> out = new TreeMap<>();
		int other = 0;
		for (Map.Entry<String, Integer> e : raw.entrySet()) {
			if (e.getValue() >= MIN_GROUP) out.put(e.getKey(), e.getValue());
			else other += e.getValue();
		}
		if (other > 0) out.put(OTHER, other);
		groupCounts = out;
		return out;
	}

	private static String prefix(String name) {
		int i = name.indexOf('_');
		return i > 0 ? name.substring(0, i) : name;
	}

	private static String groupOf(String name) {
		String p = prefix(name);
		return groups().containsKey(p) ? p : OTHER;
	}

	private static String groupLabel(String g) {
		return g.equals(OTHER) ? Messages.get(WndWikiIcon.class, "category_other") : g;
	}

	private void reopen() {
		hide();
		showWindow(new WndWikiIcon(callback));
	}

	public WndWikiIcon(Callback callback) {
		super();
		this.callback = callback;

		int height = Math.min(150, (int) (PixelScene.uiCamera.height - chrome.marginVer() - 8));
		resize(WIDTH, height);

		String f = filter.toLowerCase(Locale.ENGLISH).replace(' ', '_');
		final ArrayList<Map.Entry<String, Integer>> matches = new ArrayList<>();
		for (Map.Entry<String, Integer> e : Wiki.spriteNames().entrySet()) {
			if (!f.isEmpty() && !e.getKey().toLowerCase(Locale.ENGLISH).contains(f)) continue;
			if (!category.isEmpty() && !groupOf(e.getKey()).equals(category)) continue;
			matches.add(e);
		}
		final int pages = Math.max(1, (matches.size() + PAGE_SIZE - 1) / PAGE_SIZE);
		if (page >= pages) page = pages - 1;
		if (page < 0) page = 0;

		RenderedTextBlock title = PixelScene.renderTextBlock(
				Messages.get(WndWikiIcon.class, "title") + " " + Messages.get(WndWikiIcon.class, "page", page + 1, pages), 9);
		title.hardlight(TITLE_COLOR);
		title.maxWidth(WIDTH);
		title.setPos(0, 0);
		add(title);

		float top = title.height() + GAP;

		String label = filter.isEmpty()
				? Messages.get(WndWikiIcon.class, "search")
				: Messages.get(WndWikiIcon.class, "search_active", filter);
		RedButton search = new RedButton(label, 7) {
			@Override
			public void onClick() {
				showWindow(new WndTextInput(
						Messages.get(WndWikiIcon.class, "search_title"),
						Messages.get(WndWikiIcon.class, "search_body"),
						filter,
						30,
						false,
						Messages.get(WndWikiIcon.class, "search_confirm"),
						Messages.get(WndWikiIcon.class, "search_clear")) {
					@Override
					public void onSelect(boolean positive, String text) {
						filter = positive && text != null ? text.trim() : "";
						page = 0;
						WndWikiIcon.this.reopen();
					}
				});
			}
		};
		search.setRect(0, top, WIDTH / 2f - 1, BTN_H);
		add(search);

		String catName = category.isEmpty() ? Messages.get(WndWikiIcon.class, "category_all") : groupLabel(category);
		RedButton categoryBtn = new RedButton(Messages.get(WndWikiIcon.class, "category", catName), 7) {
			@Override
			public void onClick() {
				ArrayList<String> labels = new ArrayList<>();
				ArrayList<String> display = new ArrayList<>();
				labels.add("");
				display.add(Messages.get(WndWikiIcon.class, "category_all") + " (" + Wiki.spriteNames().size() + ")");
				for (Map.Entry<String, Integer> g : groups().entrySet()) {
					labels.add(g.getKey());
					display.add(groupLabel(g.getKey()) + " (" + g.getValue() + ")");
				}
				showWindow(new WndWikiPicker(Messages.get(WndWikiIcon.class, "category_title"), labels, display, category, null,
						new WndWikiPicker.Callback() {
					@Override
					public void onPick(int index, String label) {
						category = label;
						page = 0;
						WndWikiIcon.this.reopen();
					}
				}));
			}
		};
		categoryBtn.setRect(WIDTH / 2f + 1, top, WIDTH / 2f - 1, BTN_H);
		add(categoryBtn);
		top += BTN_H + GAP;

		float bottom = height - BTN_H;

		ScrollingGridPane grid = new ScrollingGridPane();
		add(grid);
		grid.setRect(0, top, WIDTH, bottom - top - GAP);

		int shown = 0;
		int from = page * PAGE_SIZE;
		int to = Math.min(matches.size(), from + PAGE_SIZE);
		for (int idx = from; idx < to; idx++) {
			final int sprite = matches.get(idx).getValue();
			ScrollingGridPane.GridItem cell = new ScrollingGridPane.GridItem(new ItemSprite(sprite)) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						WndWikiIcon.this.hide();
						if (WndWikiIcon.this.callback != null) WndWikiIcon.this.callback.onPick(sprite);
						return true;
					}
					return false;
				}
			};
			grid.addItem(cell);
			shown++;
		}
		if (shown == 0) {
			grid.addHeader(Messages.get(WndWikiIcon.class, "empty"));
		}
		grid.setRect(0, top, WIDTH, bottom - top - GAP);

		float navW = 20;
		RedButton prev = new RedButton(Messages.get(WndWikiIcon.class, "prev"), 7) {
			@Override
			public void onClick() {
				if (page > 0) {
					page--;
					WndWikiIcon.this.reopen();
				}
			}
		};
		prev.setRect(0, bottom, navW, BTN_H);
		add(prev);

		RedButton cancel = new RedButton(Messages.get(WndWikiIcon.class, "cancel")) {
			@Override
			public void onClick() {
				hide();
			}
		};
		cancel.setRect(navW + GAP, bottom, WIDTH - 2 * (navW + GAP), BTN_H);
		add(cancel);

		RedButton next = new RedButton(Messages.get(WndWikiIcon.class, "next"), 7) {
			@Override
			public void onClick() {
				if (page < pages - 1) {
					page++;
					WndWikiIcon.this.reopen();
				}
			}
		};
		next.setRect(WIDTH - navW, bottom, navW, BTN_H);
		add(next);
	}
}
