package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class CurrencyMarket {

	public static final int COUNT = 6;
	public static final double[] TIER_BASE = { 0.25, 1, 4, 16, 64 };
	public static final float[] TIER_CHANCE = { 45, 28, 16, 8, 3 };
	public static final String[] TIER_NOUN = { "Scrap", "Token", "Shard", "Crystal", "Relic" };
	public static final int[] TIER_SPRITE = {
		ItemSpriteSheet.GOLD, ItemSpriteSheet.ENERGY, ItemSpriteSheet.STYLUS,
		ItemSpriteSheet.CRYSTAL_KEY, ItemSpriteSheet.ANKH
	};
	private static final String[] PREFIX = { "Vor", "Kal", "Mir", "Zan", "Thu", "Oru", "Bel", "Dra", "Syl", "Gor", "Nim", "Ash", "Eld", "Fen",
			"Ael", "Bra", "Cyr", "Dov", "Ery", "Fal", "Gal", "Hel", "Ixa", "Jor", "Kyr", "Lum", "Mor", "Nyx",
			"Ola", "Pyr", "Qua", "Rhe", "Sar", "Tal", "Ulm", "Vex", "Wyn", "Xan", "Yor", "Zul", "Aur", "Bor",
			"Cael", "Dun", "Esk", "Fyr", "Grim", "Hox", "Ith", "Jex", "Kor", "Lyn", "Myr", "Nor", "Ova", "Pel",
			"Quil", "Rav", "Sev", "Tor", "Umb", "Vael", "Wex", "Xyl", "Yen", "Zeph", "Aku", "Cor", "Dha", "Eon",
			"Fia", "Gri", "Hal", "Ila", "Jun", "Kez", "Lor", "Mal", "Nev", "Orm", "Pax" };
	private static final String[] SUFFIX = { "an", "is", "or", "ex", "um", "ia", "ek", "ith", "ar", "on", "ys", "ul",
			"ax", "en", "oth", "ira", "ok", "ev", "ane", "ur", "ix", "ael", "ona", "esh",
			"ora", "yn", "uk", "el", "eth", "ium", "ash", "ov", "ine", "ak", "yx", "and",
			"orn", "ell", "min", "xer", "chron", "perton", "quer", "pone", "com", "todlyx" };

	public static final double BUY_UP = 1.12;
	public static final double BUY_OTHERS = 0.97;
	public static final double SELL_DOWN = 0.88;
	public static final double SELL_OTHERS = 1.03;
	public static final double MIN_FACTOR = 0.4;
	public static final double MAX_FACTOR = 3.0;
	public static final double HALF_LIFE = 500;

	private static final String KEYS = "market_keys";
	private static final String FACTOR = "market_factor_";
	private static final String STAMP = "market_stamp_";

	private static class Entry {
		double factor = 1;
		double stamp = 0;
	}

	private static final ArrayList<String> generated = new ArrayList<>();
	private static final HashMap<String, Entry> demand = new HashMap<>();
	private static boolean ready = false;
	private static long generatedSeed = 0;

	public static void ensure() {
		if (ready && generatedSeed == Dungeon.seed) return;
		generated.clear();
		ready = true;
		generatedSeed = Dungeon.seed;
		Random.pushGenerator( Dungeon.seed * 31L + 7L );
		try {
			HashSet<String> names = new HashSet<>();
			for (int i = 0; i < COUNT; i++) {
				int tier = Random.chances( TIER_CHANCE );
				double rel = TIER_BASE[tier] * (0.8 + Random.Float() * 0.45);
				String name;
				int guard = 0;
				do {
					name = PREFIX[Random.Int( PREFIX.length )] + SUFFIX[Random.Int( SUFFIX.length )] + " " + TIER_NOUN[tier];
				} while (!names.add( name ) && guard++ < 50);
				float hue = (i * 360f / COUNT + Random.Float() * 30f) % 360f;
				float sat = Math.min( 1f, 0.35f + 0.13f * tier );
				String id = "gen_" + i;
				Currencies.define( new CurrencyDef( id ).name( name ).color( hsv( hue, sat ) )
						.sprite( TIER_SPRITE[tier] ).value( rel ) );
				generated.add( id );
			}
		} finally {
			Random.popGenerator();
		}
	}

	public static int hsvColor( float hue, float sat ) {
		return hsv( hue, sat );
	}

	public static String randomName( int tier ) {
		return PREFIX[Random.Int( PREFIX.length )] + SUFFIX[Random.Int( SUFFIX.length )] + " " + TIER_NOUN[tier];
	}

	private static int hsv( float hue, float sat ) {
		float h = hue / 60f;
		int i = (int) h;
		float f = h - i;
		float p = 1f - sat;
		float q = 1f - sat * f;
		float t = 1f - sat * (1f - f);
		float r, g, b;
		switch (i % 6) {
			case 0: r = 1f; g = t; b = p; break;
			case 1: r = q; g = 1f; b = p; break;
			case 2: r = p; g = 1f; b = t; break;
			case 3: r = p; g = q; b = 1f; break;
			case 4: r = t; g = p; b = 1f; break;
			default: r = 1f; g = p; b = q; break;
		}
		return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
	}

	public static ArrayList<String> generatedIds() {
		ensure();
		return new ArrayList<>( generated );
	}

	public static ArrayList<String> tradableIds() {
		ensure();
		ArrayList<String> out = new ArrayList<>();
		ArrayList<String> permanent = new ArrayList<>();
		for (String id : Currencies.ids( false, true )) {
			CurrencyDef def = Currencies.def( id );
			if (def != null && def.value > 0 && !MobCurrency.isMob( id )) {
				if (def.permanent) permanent.add( id );
				else out.add( id );
			}
		}
		out.addAll( permanent );
		return out;
	}

	public static BigInteger scale() {
		return BigInteger.valueOf( 32 ).add( Dungeon.escalatingDepth().multiply( BigInteger.valueOf( 5 ) ) );
	}

	public static BigInteger unitValue( String id ) {
		CurrencyDef def = Currencies.def( id );
		if (def == null || def.value <= 0) return null;
		BigInteger v = new BigDecimal( scale() ).multiply( BigDecimal.valueOf( def.value ) ).toBigInteger();
		return v.signum() <= 0 ? BigInteger.ONE : v;
	}

	public static double relativeValue( String id ) {
		CurrencyDef def = Currencies.def( id );
		return def == null ? 0 : def.value;
	}

	private static double gameTime() {
		return Statistics.duration + Actor.now();
	}

	private static String key( Item item, String id ) {
		return item.getClass().getName() + "|" + id;
	}

	private static double decayed( Entry e ) {
		double dt = Math.max( 0, gameTime() - e.stamp );
		return 1 + (e.factor - 1) * Math.pow( 0.5, dt / HALF_LIFE );
	}

	public static double factor( Item item, String id ) {
		Entry e = demand.get( key( item, id ) );
		return e == null ? 1.0 : decayed( e );
	}

	public static int percent( Item item, String id ) {
		return (int) Math.round( (factor( item, id ) - 1) * 100 );
	}

	private static void nudge( Item item, String id, double mult ) {
		String k = key( item, id );
		Entry e = demand.get( k );
		double cur = e == null ? 1 : decayed( e );
		if (e == null) {
			e = new Entry();
			demand.put( k, e );
		}
		e.factor = Math.max( MIN_FACTOR, Math.min( MAX_FACTOR, cur * mult ) );
		e.stamp = gameTime();
	}

	public static BigInteger buyCost( Item item, BigInteger goldPrice, String id ) {
		BigInteger v = unitValue( id );
		if (v == null) return null;
		BigDecimal c = new BigDecimal( goldPrice ).multiply( BigDecimal.valueOf( factor( item, id ) ) )
				.divide( new BigDecimal( v ), 0, RoundingMode.CEILING );
		BigInteger r = c.toBigInteger();
		return r.signum() <= 0 ? BigInteger.ONE : r;
	}

	public static BigInteger sellPayout( Item item, BigInteger goldValue, String id ) {
		BigInteger v = unitValue( id );
		if (v == null) return null;
		BigDecimal c = new BigDecimal( goldValue ).multiply( BigDecimal.valueOf( factor( item, id ) ) )
				.divide( new BigDecimal( v ), 0, RoundingMode.FLOOR );
		return c.toBigInteger();
	}

	public static void onBought( Item item, String id ) {
		for (String t : tradableIds()) {
			nudge( item, t, t.equals( id ) ? BUY_UP : BUY_OTHERS );
		}
	}

	public static void onSold( Item item, String id ) {
		for (String t : tradableIds()) {
			nudge( item, t, t.equals( id ) ? SELL_DOWN : SELL_OTHERS );
		}
	}

	public static void reset() {
		generated.clear();
		demand.clear();
		ready = false;
	}

	public static void store( Bundle bundle ) {
		ArrayList<String> keys = new ArrayList<>();
		int i = 0;
		for (Map.Entry<String, Entry> e : demand.entrySet()) {
			double f = decayed( e.getValue() );
			if (Math.abs( f - 1 ) < 0.005) continue;
			keys.add( e.getKey() );
			bundle.put( FACTOR + i, Double.toString( f ) );
			bundle.put( STAMP + i, Double.toString( gameTime() ) );
			i++;
		}
		bundle.put( KEYS, keys.toArray( new String[0] ) );
	}

	public static void restore( Bundle bundle ) {
		demand.clear();
		if (!bundle.contains( KEYS )) return;
		String[] keys = bundle.getStringArray( KEYS );
		if (keys == null) return;
		for (int i = 0; i < keys.length; i++) {
			try {
				Entry e = new Entry();
				e.factor = Double.parseDouble( bundle.getString( FACTOR + i ) );
				e.stamp = Double.parseDouble( bundle.getString( STAMP + i ) );
				demand.put( keys[i], e );
			} catch (Exception ex) {
				//skip a broken entry
			}
		}
	}
}
