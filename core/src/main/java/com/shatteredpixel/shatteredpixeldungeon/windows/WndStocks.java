package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.StockMarket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.math.BigInteger;
import java.util.ArrayList;

public class WndStocks extends WndOptions {

	private final StockMarket.Market market;
	private final ArrayList<StockMarket.Company> list;

	public WndStocks( StockMarket.Market market ) {
		this( market, market.companies() );
	}

	private WndStocks( StockMarket.Market market, ArrayList<StockMarket.Company> list ) {
		super( Messages.get( WndStocks.class, market.permanent ? "title_perm" : "title_run" ),
				body( market, list ), labels( market, list ) );
		this.market = market;
		this.list = list;
	}

	static String sign( int percent ) {
		return (percent > 0 ? "+" : "") + percent + "%";
	}

	private static String body( StockMarket.Market market, ArrayList<StockMarket.Company> list ) {
		StringBuilder sb = new StringBuilder();
		sb.append( Messages.get( WndStocks.class, market.permanent ? "about_perm" : "about_run" ) );
		if (list.isEmpty()) {
			sb.append( "\n\n" ).append( Messages.get( WndStocks.class, "none" ) );
		}
		int hours = market.insightHours();
		for (StockMarket.Company c : list) {
			StockMarket.Event ev = market.currentEvent( c );
			if (ev != null) {
				sb.append( "\n\n" ).append( Messages.get( WndStocks.class, ev.boom ? "event_boom" : "event_crash", c.name ) );
			}
		}
		if (hours > 0) {
			int count = 0;
			for (StockMarket.Company c : list) count += market.upcoming( c, hours ).size();
			sb.append( "\n\n" ).append( Messages.get( WndStocks.class, "insight", hours, count ) );
		}
		return sb.toString();
	}

	private static String[] labels( StockMarket.Market market, ArrayList<StockMarket.Company> list ) {
		String[] out = new String[list.size() + 2];
		for (int i = 0; i < list.size(); i++) {
			StockMarket.Company c = list.get( i );
			out[i] = Messages.get( WndStocks.class, "row", c.name, Big.fmt( market.price( c ) ),
					Currencies.displayName( c.currency ), sign( market.percentChange( c, 60 ) ) );
		}
		out[list.size()] = Messages.get( WndStocks.class, "collect_all" );
		out[list.size() + 1] = Messages.get( WndStocks.class, "close" );
		return out;
	}

	@Override
	protected void onSelect( int index ) {
		if (index < list.size()) {
			ShatteredPixelDungeon.scene().addToFront( new WndStock( market, list.get( index ) ) );
		} else if (index == list.size()) {
			BigInteger paid = BigInteger.ZERO;
			for (StockMarket.Company c : list) paid = paid.add( market.claim( c ) );
			GLog.p( Messages.get( WndStocks.class, paid.signum() > 0 ? "collected" : "nothing_to_collect", Big.fmt( paid ) ) );
			ShatteredPixelDungeon.scene().addToFront( new WndStocks( market ) );
		}
	}

	@Override
	protected void layoutBody(float pos, String message, String... options){
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
		tfMesage.text(message, width);
		tfMesage.setPos( 0, pos );
		add( tfMesage );

		pos = tfMesage.bottom() + 2*MARGIN;

		for (int i=0; i < options.length; i++) {
			final int index = i;
			RedButton btn = new RedButton( options[i], 6 ) {
				@Override
				public void onClick() {
					hide();
					onSelect( index );
				}
			};
			if (hasIcon(i)) btn.icon(getIcon(i));
			btn.enable(enabled(i));
			add( btn );

			if (!hasInfo(i)) {
				btn.setRect(0, pos, width, BUTTON_HEIGHT);
			} else {
				btn.setRect(0, pos, width - BUTTON_HEIGHT, BUTTON_HEIGHT);
				IconButton info = new IconButton(Icons.get(Icons.INFO)){
					@Override
					public void onClick() {
						onInfo( index );
					}
				};
				info.setRect(width-BUTTON_HEIGHT, pos, BUTTON_HEIGHT, BUTTON_HEIGHT);
				add(info);
			}

			pos += BUTTON_HEIGHT + MARGIN;
		}

		resize( width, (int)(pos - MARGIN) );
	}
}
