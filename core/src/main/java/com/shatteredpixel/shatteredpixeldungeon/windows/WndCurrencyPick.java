package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

public class WndCurrencyPick extends Window {

	public static class Option {
		public String id;
		public String label;
		public int color = 0xFFFFFF;
		public boolean enabled = true;
	}

	public interface Picker {
		void onPick( String id );
	}

	private static final int W = 128;
	private static final int GAP = 2;
	private static final int BTN_H = 18;
	private static final int NAV_W = 24;
	private static final int PER_PAGE = 6;

	public WndCurrencyPick( String title, String body, ArrayList<Option> options, Picker picker ) {
		this( title, body, options, picker, 0 );
	}

	public WndCurrencyPick( final String title, final String body, final ArrayList<Option> options, final Picker picker, int page ) {
		super();

		final int pages = Math.max( 1, (options.size() + PER_PAGE - 1) / PER_PAGE );
		final int current = Math.max( 0, Math.min( page, pages - 1 ) );

		RenderedTextBlock t = PixelScene.renderTextBlock( title, 9 );
		t.hardlight( TITLE_COLOR );
		t.maxWidth( W );
		t.setPos( (W - t.width()) / 2f, GAP );
		add( t );

		RenderedTextBlock text = PixelScene.renderTextBlock( body, 6 );
		text.maxWidth( W );
		text.setPos( 0, t.bottom() + GAP );
		add( text );

		float y = text.bottom() + GAP * 2;

		if (options.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock( Messages.get( this, "none" ), 6 );
			none.maxWidth( W );
			none.setPos( 0, y );
			add( none );
			y = none.bottom() + GAP;
		}

		int from = current * PER_PAGE;
		int to = Math.min( options.size(), from + PER_PAGE );
		for (int i = from; i < to; i++) {
			final Option o = options.get( i );
			RedButton b = new RedButton( o.label, 6 ) {
				@Override
				public void onClick() {
					hide();
					picker.onPick( o.id );
				}
			};
			b.textColor( o.color );
			b.enable( o.enabled );
			b.setRect( 0, y, W, BTN_H );
			add( b );
			y += BTN_H + GAP;
		}

		if (pages > 1) {
			RedButton prev = new RedButton( Messages.get( this, "prev" ), 6 ) {
				@Override
				public void onClick() {
					hide();
					GameScene.show( new WndCurrencyPick( title, body, options, picker, current - 1 ) );
				}
			};
			prev.setRect( 0, y, NAV_W, 16 );
			prev.enable( current > 0 );
			add( prev );

			RenderedTextBlock label = PixelScene.renderTextBlock( Messages.get( this, "page", current + 1, pages ), 7 );
			label.setPos( (W - label.width()) / 2f, y + (16 - label.height()) / 2f );
			PixelScene.align( label );
			add( label );

			RedButton next = new RedButton( Messages.get( this, "next" ), 6 ) {
				@Override
				public void onClick() {
					hide();
					GameScene.show( new WndCurrencyPick( title, body, options, picker, current + 1 ) );
				}
			};
			next.setRect( W - NAV_W, y, NAV_W, 16 );
			next.enable( current < pages - 1 );
			add( next );
			y += 16 + GAP;
		}

		RedButton cancel = new RedButton( Messages.get( this, "cancel" ), 6 ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		cancel.setRect( 0, y, W, 16 );
		add( cancel );
		y += 16 + GAP;

		resize( W, (int) y );
	}
}
