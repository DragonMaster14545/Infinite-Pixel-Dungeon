package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndPagedChoice extends Window {

	public interface Callback {
		void onChoose( int index );
	}

	private static final int GAP = 2;
	private static final int BTN_H = 16;

	private final String[] labels;
	private final Callback callback;
	private final int width;
	private final int perPage;
	private final float topH;
	private final RenderedTextBlock pageText;
	private Component list;
	private RedButton prev;
	private RedButton next;
	private int page = 0;

	public WndPagedChoice( String title, String body, String[] labels, Callback callback ) {
		super();
		this.labels = labels;
		this.callback = callback;
		width = Math.min( 130, (int) PixelScene.uiCamera.width - 12 );

		float y = 0;
		RenderedTextBlock t = PixelScene.renderTextBlock( title, 8 );
		t.hardlight( TITLE_COLOR );
		t.maxWidth( width );
		t.setPos( 0, y );
		add( t );
		y += t.height() + GAP;
		RenderedTextBlock b = PixelScene.renderTextBlock( body, 6 );
		b.maxWidth( width );
		b.setPos( 0, y );
		add( b );
		y += b.height() + GAP * 2;
		topH = y;

		float avail = PixelScene.uiCamera.height - 40 - topH - 2 * ( BTN_H + GAP ) - chrome.marginVer();
		perPage = Math.max( 2, Math.min( 6, (int) ( avail / ( BTN_H + GAP ) ) ) );
		int rows = Math.min( perPage, labels.length );
		float listBottom = topH + rows * ( BTN_H + GAP );
		resize( width, (int) Math.ceil( listBottom + BTN_H + GAP + BTN_H ) );

		float navY = listBottom;
		float third = ( width - 2 * GAP ) / 3f;
		prev = new RedButton( "<", 8 ) {
			@Override
			public void onClick() {
				page = Math.max( 0, page - 1 );
				rebuild();
			}
		};
		prev.setRect( 0, navY, third, BTN_H );
		add( prev );
		pageText = PixelScene.renderTextBlock( "", 6 );
		pageText.maxWidth( (int) third );
		add( pageText );
		next = new RedButton( ">", 8 ) {
			@Override
			public void onClick() {
				page = Math.min( pages() - 1, page + 1 );
				rebuild();
			}
		};
		next.setRect( 2 * ( third + GAP ), navY, third, BTN_H );
		add( next );
		RedButton close = new RedButton( Messages.get( WndDuel.class, "close" ), 7 ) {
			@Override
			public void onClick() {
				WndPagedChoice.this.hide();
			}
		};
		close.setRect( 0, navY + BTN_H + GAP, width, BTN_H );
		add( close );
		rebuild();
	}

	private int pages() {
		return Math.max( 1, ( labels.length + perPage - 1 ) / perPage );
	}

	private void rebuild() {
		if ( list != null ) {
			remove( list );
			list.destroy();
		}
		list = new Component();
		add( list );
		int from = page * perPage;
		for (int k = 0; k < perPage && from + k < labels.length; k++) {
			final int idx = from + k;
			RedButton rb = new RedButton( fit( labels[idx], width * 7f / 6f ), 6 ) {
				@Override
				public void onClick() {
					WndPagedChoice.this.hide();
					callback.onChoose( idx );
				}
			};
			rb.setRect( 0, topH + k * ( BTN_H + GAP ), width, BTN_H );
			list.add( rb );
		}
		prev.enable( page > 0 );
		next.enable( page < pages() - 1 );
		pageText.text( ( page + 1 ) + "/" + pages() );
		float third = ( width - 2 * GAP ) / 3f;
		float rows = Math.min( perPage, labels.length );
		pageText.setPos( third + GAP + ( third - pageText.width() ) / 2f, topH + rows * ( BTN_H + GAP ) + ( BTN_H - pageText.height() ) / 2f );
	}

	public static String fit( String s, float px ) {
		int max = Math.max( 4, (int) ( px / 4.4f ) );
		return s.length() <= max ? s : s.substring( 0, max - 1 ) + ".";
	}
}
