package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.currency.StockMarket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.math.BigInteger;
import java.util.ArrayList;

public class WndStock extends WndOptions {

	private static final int[] QTY = { 1, 10, 100 };

	private static class Snap {
		String title;
		String body;
		String[] labels;
		boolean[] on;
	}

	private static Snap current = null;

	private final StockMarket.Market market;
	private final StockMarket.Company company;

	public WndStock( StockMarket.Market market, StockMarket.Company company ) {
		this( market, company, snap( market, company ) );
	}

	private WndStock( StockMarket.Market market, StockMarket.Company company, Snap s ) {
		super( s.title, s.body, s.labels );
		this.market = market;
		this.company = company;
	}

	private static Snap snap( StockMarket.Market m, StockMarket.Company c ) {
		Snap s = new Snap();
		String cur = Currencies.displayName( c.currency );
		StockMarket.Holding h = m.holding( c );
		BigInteger price = m.price( c );
		BigInteger value = m.value( c );
		BigInteger pending = m.claimable( c );
		BigInteger maxBuy = m.maxBuy( c );
		BigInteger sellable = m.sellable( c );

		s.title = c.name;
		StringBuilder sb = new StringBuilder();
		sb.append( Messages.get( WndStock.class, "header", StockMarket.rarityName( c.tier ), cur ) );
		sb.append( "\n" ).append( Messages.get( WndStock.class, "price", Big.fmt( price ), cur,
				WndStocks.sign( m.percentChange( c, 60 ) ), WndStocks.sign( m.percentChange( c, 1440 ) ) ) );
		sb.append( "\n" ).append( Messages.get( WndStock.class, "holding", Big.fmt( h.shares ), Big.fmt( value ), cur ) );
		if (h.shares.signum() > 0) {
			BigInteger avg = h.cost.divide( h.shares );
			BigInteger pl = value.subtract( h.cost );
			sb.append( "\n" ).append( Messages.get( WndStock.class, "profit", Big.fmt( avg ), (pl.signum() > 0 ? "+" : "") + Big.fmt( pl ), cur ) );
		}
		sb.append( "\n" ).append( Messages.get( WndStock.class, "dividend",
				Big.fmt( pending ), cur, Math.round( m.monthlyRate( c ) * 1000 ) / 10f, m.capDays() ) );
		sb.append( "\n" ).append( Messages.get( WndStock.class, "fee", m.feeBp() / 100f ) );
		BigInteger locked = m.locked( c );
		if (locked.signum() > 0) {
			long mins = Math.max( 1, ( m.lockEnds( c ) - System.currentTimeMillis() ) / 60000L );
			sb.append( "\n" ).append( Messages.get( WndStock.class, "locked", Big.fmt( locked ), mins / 60, mins % 60 ) );
		}
		long daysLeft = Math.max( 0, ( StockMarket.monthEndMillis( m.month() ) - System.currentTimeMillis() ) / 86400000L );
		sb.append( "\n" ).append( Messages.get( WndStock.class, "month_end", daysLeft ) );

		StockMarket.Event ev = m.currentEvent( c );
		if (ev != null) sb.append( "\n" ).append( Messages.get( WndStocks.class, ev.boom ? "event_boom" : "event_crash", c.name ) );
		int hours = m.insightHours();
		if (hours > 0) {
			ArrayList<StockMarket.Event> next = m.upcoming( c, hours );
			for (StockMarket.Event e : next) {
				int mins = (int) Math.max( 0, Math.round( e.startMin - StockMarket.nowMin() ) );
				sb.append( "\n" ).append( Messages.get( WndStock.class, e.boom ? "soon_boom" : "soon_crash", mins / 60, mins % 60 ) );
			}
		}

		int lvl = m.perkLevel( c.tier );
		sb.append( "\n\n" ).append( Messages.get( WndStock.class, "perk_" + c.tier, lvl ) );
		if (lvl < StockMarket.PERK_SHARES.length) {
			sb.append( " " ).append( Messages.get( WndStock.class, "perk_next", StockMarket.PERK_SHARES[lvl] ) );
		}
		s.body = sb.toString();

		ArrayList<String> labels = new ArrayList<>();
		ArrayList<Boolean> on = new ArrayList<>();
		for (int q : QTY) {
			BigInteger n = BigInteger.valueOf( q );
			labels.add( Messages.get( WndStock.class, "buy", q, Big.fmt( m.buyCost( c, n ) ) ) );
			on.add( maxBuy.compareTo( n ) >= 0 );
		}
		labels.add( Messages.get( WndStock.class, "buy_max", Big.fmt( maxBuy ) ) );
		on.add( maxBuy.signum() > 0 );
		for (int q : QTY) {
			BigInteger n = BigInteger.valueOf( q );
			labels.add( Messages.get( WndStock.class, "sell", q, Big.fmt( m.sellPayout( c, n ) ) ) );
			on.add( sellable.compareTo( n ) >= 0 );
		}
		labels.add( Messages.get( WndStock.class, "sell_all", Big.fmt( m.sellPayout( c, sellable ) ) ) );
		on.add( sellable.signum() > 0 );
		labels.add( Messages.get( WndStock.class, "collect", Big.fmt( pending ) ) );
		on.add( pending.signum() > 0 );
		labels.add( Messages.get( WndStock.class, "back" ) );
		on.add( true );

		s.labels = labels.toArray( new String[0] );
		s.on = new boolean[on.size()];
		for (int i = 0; i < s.on.length; i++) s.on[i] = on.get( i );
		current = s;
		return s;
	}

	@Override
	protected boolean enabled( int index ) {
		return current == null || index >= current.on.length || current.on[index];
	}

	@Override
	protected void onSelect( int index ) {
		String cur = Currencies.displayName( company.currency );
		StockMarket.Holding h = market.holding( company );
		boolean again = true;
		if (index < 3) {
			BigInteger n = BigInteger.valueOf( QTY[index] );
			BigInteger cost = market.buyCost( company, n );
			if (market.buy( company, n )) GLog.p( Messages.get( WndStock.class, "bought", QTY[index], Big.fmt( cost ), cur ) );
		} else if (index == 3) {
			BigInteger n = market.maxBuy( company );
			BigInteger cost = market.buyCost( company, n );
			if (market.buy( company, n )) GLog.p( Messages.get( WndStock.class, "bought", Big.fmt( n ), Big.fmt( cost ), cur ) );
		} else if (index < 7) {
			BigInteger n = BigInteger.valueOf( QTY[index - 4] );
			BigInteger pay = market.sell( company, n );
			if (pay != null) GLog.p( Messages.get( WndStock.class, "sold", QTY[index - 4], Big.fmt( pay ), cur ) );
		} else if (index == 7) {
			BigInteger n = market.sellable( company );
			BigInteger pay = market.sell( company, n );
			if (pay != null) GLog.p( Messages.get( WndStock.class, "sold", Big.fmt( n ), Big.fmt( pay ), cur ) );
		} else if (index == 8) {
			BigInteger paid = market.claim( company );
			if (paid.signum() > 0) GLog.p( Messages.get( WndStocks.class, "collected", Big.fmt( paid ) ) );
		} else {
			again = false;
			ShatteredPixelDungeon.scene().addToFront( new WndStocks( market ) );
		}
		if (again) ShatteredPixelDungeon.scene().addToFront( new WndStock( market, company ) );
	}
}
