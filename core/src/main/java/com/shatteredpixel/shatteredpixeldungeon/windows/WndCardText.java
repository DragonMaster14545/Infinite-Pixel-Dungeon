package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndCardText extends Window {

	private static final int GAP = 2;
	private static final int BTN_H = 16;
	private ScrollPane pane;
	private float paneTop, paneH;
	private int paneW;

	public WndCardText( String title, String body ) {
		this( title, body, null );
	}

	public WndCardText( String title, String body, final Runnable back ) {
		super();
		int width = Math.min( 140, (int) PixelScene.uiCamera.width - 12 );
		float y = 0;

		RenderedTextBlock t = PixelScene.renderTextBlock( title, 8 );
		t.hardlight( TITLE_COLOR );
		t.maxWidth( width );
		t.setPos( 0, y );
		add( t );
		y = (float) Math.ceil( t.bottom() ) + GAP;

		RenderedTextBlock text = PixelScene.renderTextBlock( body, 6 );
		text.maxWidth( width - 4 );
		text.setPos( 0, 0 );

		float maxH = PixelScene.uiCamera.height - 50 - chrome.marginVer() - y - BTN_H - GAP;
		float h = (float) Math.floor( Math.min( text.height() + 2, Math.max( 40, maxH ) ) );

		paneTop = y;
		paneW = width;
		paneH = h;
		y += h + GAP;

		int half = (int) ( ( width - GAP ) / 2f );
		if ( back != null ) {
			RedButton b = new RedButton( Messages.get( WndDuel.class, "back" ), 7 ) {
				@Override
				public void onClick() {
					hide();
					back.run();
				}
			};
			b.setRect( 0, y, half, BTN_H );
			add( b );
			RedButton c = new RedButton( Messages.get( WndDuel.class, "close" ), 7 ) {
				@Override
				public void onClick() {
					hide();
				}
			};
			c.setRect( half + GAP, y, width - half - GAP, BTN_H );
			add( c );
		} else {
			RedButton c = new RedButton( Messages.get( WndDuel.class, "close" ), 7 ) {
				@Override
				public void onClick() {
					hide();
				}
			};
			c.setRect( 0, y, width, BTN_H );
			add( c );
		}

		resize( width, (int) Math.ceil( y + BTN_H ) );

		pane = new ScrollPane( new Component() );
		add( pane );
		Component content = pane.content();
		content.add( text );
		content.setSize( width, text.height() + 2 );
		pane.setRect( 0, paneTop, paneW, paneH );
	}

	@Override
	public void resize( int w, int h ) {
		super.resize( w, h );
		relayoutPane();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		relayoutPane();
	}

	private void relayoutPane() {
		if ( pane != null ) pane.setRect( 0, paneTop, paneW, paneH );
	}
}
