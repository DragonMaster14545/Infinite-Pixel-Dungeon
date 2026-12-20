package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;

public class WndFolderPick extends Window {

	public interface Callback {
		void onPick( String path );
	}

	private static final int ROW_H = 13;
	private static final int BTN_H = 16;

	private final ArrayList<String> options = new ArrayList<>();
	private final int width;

	public WndFolderPick( String title, ArrayList<String> folders, String current, String exclude, final Callback callback ) {
		super();
		width = Math.min( 140, (int) PixelScene.uiCamera.width - chrome.marginHor() - 6 );
		int maxH = (int) PixelScene.uiCamera.height - chrome.marginVer() - 6;

		options.add( "" );
		for (String f : folders) {
			if (exclude != null && !exclude.isEmpty() && Folders.within( f, exclude )) continue;
			options.add( f );
		}

		RenderedTextBlock head = PixelScene.renderTextBlock( title, 9 );
		head.hardlight( TITLE_COLOR );
		head.maxWidth( width );
		head.setPos( 0, 0 );
		add( head );

		float top = head.height() + 2;
		float listH = Math.min( options.size() * ROW_H, Math.max( 4 * ROW_H, maxH - top - BTN_H - 2 ) );
		resize( width, (int) Math.ceil( top + listH + 2 + BTN_H ) );

		ScrollPane pane = new ScrollPane( new Component() ) {
			@Override
			public void onClick( float x, float yy ) {
				if (x < 0 || x > width || yy < 0) return;
				int row = (int) ( yy / ROW_H );
				if (row < 0 || row >= options.size()) return;
				String picked = options.get( row );
				hide();
				callback.onPick( picked );
			}
		};
		add( pane );
		pane.setRect( 0, top, width, listH );
		Component content = pane.content();
		for (int i = 0; i < options.size(); i++) {
			String p = options.get( i );
			float y = i * ROW_H;
			ColorBlock bg = new ColorBlock( width, ROW_H - 1, p.equals( current ) ? 0x99524A1A : ( i % 2 == 0 ? 0x99383B34 : 0x9953564D ) );
			bg.y = y;
			content.add( bg );
			String text = p.isEmpty() ? Messages.get( WndFolderPick.class, "root" ) : Folders.label( p );
			RenderedTextBlock t = PixelScene.renderTextBlock( text, 7 );
			t.maxWidth( width - 6 );
			t.setPos( 3, y + 2 );
			content.add( t );
		}
		content.setSize( width, Math.max( ROW_H, options.size() * ROW_H ) );
		pane.setSize( width, listH );

		RedButton cancel = new RedButton( Messages.get( WndFolderPick.class, "cancel" ), 7 ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		cancel.setRect( 0, top + listH + 2, width, BTN_H );
		add( cancel );
	}
}
