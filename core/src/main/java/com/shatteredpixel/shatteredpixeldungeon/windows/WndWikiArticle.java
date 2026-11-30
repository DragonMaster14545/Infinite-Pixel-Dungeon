package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.journal.Wiki;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndWikiArticle extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 160;
	private static final int GAP = 2;
	private static final int BTN_H = 16;

	private static String pinLabel(Wiki.Article article) {
		return Messages.get(WndWikiArticle.class, Wiki.isPinned(article) ? "unpin" : "pin");
	}

	public WndWikiArticle(final Wiki.Article article, final Runnable onChange) {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		int maxHeight = (int) (PixelScene.uiCamera.height - chrome.marginVer() - 8);

		IconTitle iconTitle = new IconTitle(new ItemSprite(article.icon), article.title);
		iconTitle.setRect(0, 0, width, 0);
		add(iconTitle);
		float top = iconTitle.bottom() + GAP;

		Component content = new Component();
		RenderedTextBlock text = PixelScene.renderTextBlock(article.body == null ? "" : article.body, 6);
		text.maxWidth(width);
		text.setPos(0, 0);
		content.add(text);
		int contentHeight = (int) Math.ceil(text.bottom()) + GAP;
		content.setSize(width, contentHeight);

		int reserve = BTN_H + GAP;
		int view = Math.min(contentHeight, Math.max(20, maxHeight - (int) Math.ceil(top) - reserve));
		resize(width, (int) Math.ceil(top) + view + reserve);

		ScrollPane pane = new ScrollPane(content);
		add(pane);
		pane.setRect(0, (int) Math.ceil(top), width, view);
		pane.setSize(pane.width(), pane.height());
		pane.scrollTo(0, 0);

		RedButton pin = new RedButton(pinLabel(article), 7) {
			@Override
			public void onClick() {
				Wiki.setPinned(article, !Wiki.isPinned(article));
				text(pinLabel(article));
				if (onChange != null) onChange.run();
			}
		};
		pin.setRect(0, (int) Math.ceil(top) + view + GAP, width, BTN_H);
		add(pin);
	}
}
