package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

public class WndCurrencyLog extends WndOptions {

	private final String id;
	private final int page;

	public WndCurrencyLog( String id, int page ) {
		super( id == null ? Messages.get( WndCurrencyLog.class, "title" )
						: Messages.get( WndCurrencyLog.class, "title_for", Currencies.displayName( id ) ),
				text( id ), Messages.get( WndCurrencyLog.class, "back" ) );
		this.id = id;
		this.page = page;
	}

	private static String text( String id ) {
		ArrayList<CurrencyLog.Entry> list = CurrencyLog.recent( id, CurrencyLog.MAX );
		if (list.isEmpty()) return Messages.get( WndCurrencyLog.class, "empty" );
		StringBuilder sb = new StringBuilder();
		for (CurrencyLog.Entry e : list) {
			if (sb.length() > 0) sb.append( "\n" );
			sb.append( CurrencyLog.format( e ) );
		}
		return sb.toString();
	}

	@Override
	protected void onSelect( int index ) {
		if (id == null) {
			GameScene.show( new WndWallet( page ) );
		} else {
			GameScene.show( new WndCurrencyActions( id, page ) );
		}
	}
}
