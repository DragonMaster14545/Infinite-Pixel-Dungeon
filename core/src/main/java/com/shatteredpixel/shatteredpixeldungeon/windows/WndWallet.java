package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.noosa.ColorBlock;

public class WndWallet extends Window {

	private static final int W = 128;
	private static final int PAGE = 7;
	private static final int ROW = 14;
	private static final int GAP = 2;

	public WndWallet( int page ) {
		super();

		ArrayList<String> ids = Currencies.ids( true, false );
		int pages = Math.max( 1, (ids.size() + PAGE - 1) / PAGE );
		final int p = Math.max( 0, Math.min( pages - 1, page ) );

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title", p + 1, pages ), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (W - title.width()) / 2f, GAP );
		add( title );

		float y = title.bottom() + GAP * 2;
		int from = p * PAGE;
		int to = Math.min( ids.size(), from + PAGE );

		for (int i = from; i < to; i++) {
			String id = ids.get( i );
			int rgb = Currencies.color( id );

			ColorBlock swatch = new ColorBlock( 4, ROW - 4, 0xFF000000 | rgb );
			swatch.x = 0;
			swatch.y = y + 2;
			add( swatch );

			RenderedTextBlock name = PixelScene.renderTextBlock( Currencies.displayName( id ), 6 );
			name.hardlight( rgb );
			name.setPos( 7, y + (ROW - name.height()) / 2f );
			add( name );

			RenderedTextBlock amount = PixelScene.renderTextBlock( Big.fmt( Currencies.get( id ) ), 6 );
			amount.setPos( W - amount.width(), y + (ROW - amount.height()) / 2f );
			add( amount );

			y += ROW;
		}

		if (ids.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock( Messages.get( this, "none" ), 6 );
			none.maxWidth( W );
			none.setPos( 0, y );
			add( none );
			y = none.bottom();
		}

		y += GAP * 2;
		float third = (W - GAP * 2) / 3f;

		RedButton prev = new RedButton( "<", 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndWallet( p - 1 ) );
			}
		};
		prev.enable( p > 0 );
		prev.setRect( 0, y, third, 16 );
		add( prev );

		RedButton close = new RedButton( Messages.get( this, "close" ), 7 ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		close.setRect( third + GAP, y, third, 16 );
		add( close );

		RedButton next = new RedButton( ">", 7 ) {
			@Override
			public void onClick() {
				hide();
				GameScene.show( new WndWallet( p + 1 ) );
			}
		};
		next.enable( p < pages - 1 );
		next.setRect( (third + GAP) * 2, y, third, 16 );
		add( next );
		y += 16 + GAP;

		resize( W, (int) y );
	}
}
