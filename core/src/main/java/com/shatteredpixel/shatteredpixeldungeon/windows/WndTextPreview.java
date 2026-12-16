package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndTextPreview extends Window {

	private static final int GAP = 2;
	private static final int BTN_H = 16;

	public WndTextPreview( String title, String text ) {
		super();

		int width = Math.min( 220, (int) PixelScene.uiCamera.width - chrome.marginHor() - 8 );

		float y = 0;
		RenderedTextBlock head = PixelScene.renderTextBlock( title, 9 );
		head.hardlight( TITLE_COLOR );
		head.maxWidth( width );
		head.setPos( 0, y );
		add( head );
		y += head.height() + GAP;

		Component box = new Component();
		RenderedTextBlock body = PixelScene.renderTextBlock( text.isEmpty() ? Messages.get( this, "empty" ) : text, 6 );
		body.maxWidth( width );
		body.setPos( 0, 0 );
		box.add( body );
		box.setSize( width, body.height() );

		float maxH = PixelScene.uiCamera.height - chrome.marginVer() - y - BTN_H - GAP - 8;
		float h = Math.max( 24, Math.min( body.height(), maxH ) );
		ScrollPane pane = new ScrollPane( box );
		add( pane );
		final float paneY = y;
		pane.setRect( 0, paneY, width, h );
		y += h + GAP;

		RedButton back = new RedButton( Messages.get( this, "back" ) ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		back.setRect( 0, y, width, BTN_H );
		add( back );

		resize( width, (int) Math.ceil( y + BTN_H ) );
		pane.setRect( 0, paneY, width, h );
	}
}
