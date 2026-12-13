package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShopLedger;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.RentedVaultLink;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;

public class CurrencyShop {

	public static final int PERMANENT = 0;
	public static final int TEMPORARY = 1;

	public static final int LOT = 10;
	public static final int CURRENCY_SLOTS = 5;
	public static final int BASE_ITEMS = 5;
	public static final int LINK_ITEMS = 8;

	public static final int LINK_TURNS = 25;
	public static final int LINK_CAP = 2000;
	public static final int LINK_RUBIES = 3;
	public static final int LINK_GOLD_SCALES = 20;
	public static final double LINK_DISCOUNT = 0.25;

	public static final double RUBY_LOT_MARKUP = 1.5;
	public static final double GOLD_LOT_MARKUP = 1.25;
	public static final int ITEM_MARKUP = 4;

	private static final String FILE = "currencyshop.dat";
	private static final String DAY = "day";
	private static final String MASK = "mask";

	private static boolean loaded = false;
	private static long savedDay = -1;
	private static long savedMask = 0;

	public static class Offer {
		public Item item;
		public String currency;
		public BigInteger amount;
		public String payId;
		public BigInteger baseCost;
		public boolean linkOnly;
		public int index;
		public boolean sold;

		public boolean isItem() {
			return item != null;
		}

		public BigInteger cost() {
			if (!RentedVaultLink.active()) return baseCost;
			BigInteger c = new BigDecimal( baseCost ).multiply( BigDecimal.valueOf( 1 - LINK_DISCOUNT ) )
					.setScale( 0, RoundingMode.CEILING ).toBigInteger();
			return c.signum() <= 0 ? BigInteger.ONE : c;
		}

		public boolean visible() {
			return !linkOnly || RentedVaultLink.active();
		}

		public String label() {
			String what = isItem() ? item.name() : Big.fmt( amount ) + " " + Currencies.displayName( currency );
			return what + " - " + Currencies.fmt( payId, cost() );
		}
	}

	public static long day() {
		return System.currentTimeMillis() / 86400000L;
	}

	private static void load() {
		if (loaded) return;
		loaded = true;
		try {
			if (FileUtils.fileExists( FILE )) {
				Bundle b = FileUtils.bundleFromFile( FILE );
				savedDay = b.contains( DAY ) ? b.getLong( DAY ) : -1;
				savedMask = Long.parseLong( b.getString( MASK ) );
			}
		} catch (Exception e) {
			savedDay = -1;
			savedMask = 0;
		}
		if (savedDay != day()) {
			savedDay = day();
			savedMask = 0;
		}
	}

	private static void save() {
		try {
			Bundle b = new Bundle();
			b.put( DAY, savedDay );
			b.put( MASK, Long.toString( savedMask ) );
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static long seed( int shop ) {
		if (shop == PERMANENT) return day() * 31L + 7L;
		return Dungeon.seed * 31L + Dungeon.depth * 977L + 13L;
	}

	private static ArrayList<String> candidates( int shop ) {
		ArrayList<String> out = new ArrayList<>();
		for (String id : Currencies.ids( false, true )) {
			CurrencyDef def = Currencies.def( id );
			if (def == null || def.value <= 0) continue;
			if (shop == PERMANENT ? def.permanent : !def.permanent) out.add( id );
		}
		return out;
	}

	private static BigInteger rubyPrice( BigInteger gold ) {
		BigInteger r = new BigDecimal( gold ).divide( new BigDecimal( CurrencyMarket.scale() ), 0, RoundingMode.CEILING ).toBigInteger();
		return r.signum() <= 0 ? BigInteger.ONE : r;
	}

	private static boolean sold( int shop, int index ) {
		long bit = 1L << index;
		if (shop == PERMANENT) {
			load();
			return (savedMask & bit) != 0;
		}
		return Dungeon.hero != null && (ShopLedger.get().mask & bit) != 0;
	}

	private static void markSold( int shop, int index ) {
		long bit = 1L << index;
		if (shop == PERMANENT) {
			load();
			savedMask |= bit;
			save();
		} else {
			ShopLedger.get().mask |= bit;
		}
	}

	public static ArrayList<Offer> offers( int shop ) {
		ArrayList<Offer> out = new ArrayList<>();
		ArrayList<String> ids = candidates( shop );
		Random.pushGenerator( seed( shop ) );
		try {
			Collections.shuffle( ids, new java.util.Random( Random.Long() ) );
			int idx = 0;
			for (int i = 0; i < CURRENCY_SLOTS; i++, idx++) {
				if (i >= ids.size()) continue;
				String id = ids.get( i );
				Offer o = new Offer();
				o.index = idx;
				o.currency = id;
				o.amount = BigInteger.valueOf( LOT );
				if (shop == PERMANENT) {
					o.payId = Currencies.RUBY;
					o.baseCost = BigInteger.valueOf( Math.max( 1L, (long) Math.ceil( LOT * CurrencyConvert.worth( id ) * RUBY_LOT_MARKUP ) ) );
				} else {
					o.payId = Currencies.GOLD;
					BigInteger unit = CurrencyMarket.unitValue( id );
					if (unit == null) continue;
					o.baseCost = new BigDecimal( unit ).multiply( BigDecimal.valueOf( LOT * GOLD_LOT_MARKUP ) )
							.setScale( 0, RoundingMode.CEILING ).toBigInteger();
				}
				o.sold = sold( shop, idx );
				out.add( o );
			}
			for (int i = 0; i < LINK_ITEMS; i++) {
				int slot = CURRENCY_SLOTS + i;
				Item item = null;
				for (int t = 0; t < 8 && item == null; t++) {
					Item c = Generator.randomUsingDefaults();
					if (c != null && !(c instanceof Gold)) item = c;
				}
				if (item == null) continue;
				item.identify( false );
				item.cursed = false;
				BigInteger gold = item.value().multiply( BigInteger.valueOf( ITEM_MARKUP ) ).max( BigInteger.ONE );
				Offer o = new Offer();
				o.index = slot;
				o.item = item;
				o.linkOnly = i >= BASE_ITEMS;
				if (ids.isEmpty()) {
					o.payId = shop == PERMANENT ? Currencies.RUBY : Currencies.GOLD;
					o.baseCost = shop == PERMANENT ? rubyPrice( gold ) : gold;
				} else {
					String pay = ids.get( Random.Int( ids.size() ) );
					BigInteger c = CurrencyMarket.buyCost( item, gold, pay );
					if (c == null) continue;
					o.payId = pay;
					o.baseCost = c;
				}
				o.sold = sold( shop, slot );
				out.add( o );
			}
		} finally {
			Random.popGenerator();
		}
		return out;
	}

	public static boolean buy( int shop, Offer o ) {
		if (o.sold || !o.visible() || Dungeon.hero == null) return false;
		BigInteger cost = o.cost();
		if (!Currencies.canAfford( o.payId, cost )) {
			GLog.w( Messages.get( CurrencyShop.class, "cant_afford" ) );
			return false;
		}
		Currencies.spend( o.payId, cost );
		if (o.isItem()) {
			Item item = o.item;
			if (!item.doPickUp( Dungeon.hero )) {
				Dungeon.level.drop( item, Dungeon.hero.pos ).sprite.drop();
			}
			CurrencyMarket.onBought( item, o.payId );
			GLog.p( Messages.get( CurrencyShop.class, "bought", item.name() ) );
		} else {
			Currencies.add( o.currency, o.amount );
			GLog.p( Messages.get( CurrencyShop.class, "bought", Currencies.fmt( o.currency, o.amount ) ) );
		}
		markSold( shop, o.index );
		o.sold = true;
		return true;
	}

	public static BigInteger linkGoldCost() {
		return CurrencyMarket.scale().multiply( BigInteger.valueOf( LINK_GOLD_SCALES ) );
	}

	public static boolean buyLink( boolean withRubies ) {
		if (Dungeon.hero == null) return false;
		String id = withRubies ? Currencies.RUBY : Currencies.GOLD;
		BigInteger cost = withRubies ? BigInteger.valueOf( LINK_RUBIES ) : linkGoldCost();
		RentedVaultLink cur = RentedVaultLink.find( Dungeon.hero );
		if (cur != null && cur.turns() >= LINK_CAP) {
			GLog.w( Messages.get( CurrencyShop.class, "link_full" ) );
			return false;
		}
		if (!Currencies.spend( id, cost )) {
			GLog.w( Messages.get( CurrencyShop.class, "cant_afford" ) );
			return false;
		}
		RentedVaultLink.rent( Dungeon.hero, LINK_TURNS );
		GLog.p( Messages.get( CurrencyShop.class, "link_bought", LINK_TURNS ) );
		return true;
	}
}
