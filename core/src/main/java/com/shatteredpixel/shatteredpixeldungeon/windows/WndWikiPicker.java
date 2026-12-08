package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Wiki;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class WndWikiPicker extends Window {

	public interface Callback {
		void onPick(int index, String label);
	}

	private static final int WIDTH = 124;
	private static final int BTN_H = 16;
	private static final int GAP = 2;

	static void showWindow(Window window) {
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show(window);
		} else {
			ShatteredPixelDungeon.scene().addToFront(window);
		}
	}

	public WndWikiPicker(String title, final ArrayList<String> labels, ArrayList<String> display, String current, String newLabel, final Callback callback) {
		super();

		int maxHeight = (int) (PixelScene.uiCamera.height - chrome.marginVer() - 8);

		RenderedTextBlock heading = PixelScene.renderTextBlock(title, 9);
		heading.hardlight(TITLE_COLOR);
		heading.maxWidth(WIDTH);
		heading.setPos(0, 0);
		add(heading);

		float top = heading.height() + GAP;
		int footerRows = newLabel == null ? 1 : 2;
		float footer = footerRows * (BTN_H + GAP);

		float y = labels.size() * (BTN_H + GAP);

		int view = (int) Math.min(Math.max(y, 1), Math.max(40, maxHeight - Math.ceil(top) - footer));
		resize(WIDTH, (int) Math.ceil(top) + view + (int) footer);

		ScrollPane pane = new ScrollPane(new Component());
		add(pane);
		pane.setRect(0, (int) Math.ceil(top), WIDTH, view);
		Component content = pane.content();

		y = 0;
		for (int i = 0; i < labels.size(); i++) {
			final int idx = i;
			String text = (labels.get(i).equals(current) ? "> " : "") + display.get(i);
			RedButton b = new RedButton(text, 7) {
				@Override
				public void onClick() {
					hide();
					callback.onPick(idx, labels.get(idx));
				}
			};
			b.setRect(0, y, WIDTH, BTN_H);
			content.add(b);
			y += BTN_H + GAP;
		}
		content.setSize(WIDTH, Math.max(1, y));
		pane.setSize(pane.width(), pane.height());
		pane.scrollTo(0, 0);

		float fy = (int) Math.ceil(top) + view + GAP;
		if (newLabel != null) {
			RedButton add = new RedButton(newLabel, 7) {
				@Override
				public void onClick() {
					hide();
					callback.onPick(-1, null);
				}
			};
			add.setRect(0, fy, WIDTH, BTN_H);
			add(add);
			fy += BTN_H + GAP;
		}
		RedButton cancel = new RedButton(Messages.get(WndWikiPicker.class, "cancel"), 7) {
			@Override
			public void onClick() {
				hide();
			}
		};
		cancel.setRect(0, fy, WIDTH, BTN_H);
		add(cancel);
	}

	public static void pickCategory(String title, String current, final Callback callback) {
		ArrayList<String> names = Wiki.categoryNames();
		showWindow(new WndWikiPicker(title, names, new ArrayList<>(names), current,
				Messages.get(WndWikiPicker.class, "new"), new Callback() {
			@Override
			public void onPick(int index, String label) {
				if (index >= 0) {
					callback.onPick(index, label);
					return;
				}
				showWindow(new WndTextInput(
						Messages.get(WndWikiPicker.class, "new_title"),
						Messages.get(WndWikiPicker.class, "new_body"),
						"",
						120,
						false,
						Messages.get(WndWikiPicker.class, "confirm"),
						Messages.get(WndWikiPicker.class, "cancel")) {
					@Override
					public void onSelect(boolean positive, String text) {
						if (!positive || text == null || text.trim().isEmpty()) return;
						callback.onPick(-1, text.trim());
					}
				});
			}
		}));
	}

	public static void manageCategories(final Callback done) {
		final LinkedHashMap<String, int[]> counts = Wiki.categoryCounts();
		final ArrayList<String> names = new ArrayList<>(counts.keySet());
		ArrayList<String> display = new ArrayList<>();
		for (Map.Entry<String, int[]> e : counts.entrySet()) {
			display.add(e.getKey() + " (" + e.getValue()[0] + ")");
		}
		showWindow(new WndWikiPicker(Messages.get(WndWikiPicker.class, "manage_title"), names, display, null, null, new Callback() {
			@Override
			public void onPick(int index, final String from) {
				final int custom = counts.get(from)[1];
				showWindow(new WndOptions(
						from,
						Messages.get(WndWikiPicker.class, "manage_prompt"),
						Messages.get(WndWikiPicker.class, "rename"),
						Messages.get(WndWikiPicker.class, "merge"),
						Messages.get(WndWikiPicker.class, "cancel")) {
					@Override
					protected void onSelect(int choice) {
						if (choice == 2) return;
						if (custom == 0) {
							showWindow(new WndMessage(Messages.get(WndWikiPicker.class, "not_editable")));
							return;
						}
						if (choice == 0) {
							showWindow(new WndTextInput(
									Messages.get(WndWikiPicker.class, "rename_title"),
									Messages.get(WndWikiPicker.class, "rename_body"),
									from,
									120,
									false,
									Messages.get(WndWikiPicker.class, "confirm"),
									Messages.get(WndWikiPicker.class, "cancel")) {
								@Override
								public void onSelect(boolean positive, String text) {
									if (!positive || text == null || text.trim().isEmpty()) return;
									Wiki.renameCategory(from, text.trim());
									done.onPick(-1, text.trim());
								}
							});
						} else {
							ArrayList<String> others = new ArrayList<>(names);
							others.remove(from);
							showWindow(new WndWikiPicker(Messages.get(WndWikiPicker.class, "merge_title"), others, new ArrayList<>(others), null, null, new Callback() {
								@Override
								public void onPick(int i, String label) {
									Wiki.renameCategory(from, label);
									done.onPick(i, label);
								}
							}));
						}
					}
				});
			}
		}));
	}
}
