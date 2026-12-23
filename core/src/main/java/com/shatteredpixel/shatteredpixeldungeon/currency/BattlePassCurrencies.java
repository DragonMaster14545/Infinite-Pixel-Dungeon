package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.BattlePass;
import com.shatteredpixel.shatteredpixeldungeon.items.CurrencyItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;

public class BattlePassCurrencies {

	public static final String PREFIX = "bp_";
	public static final int RARITIES = 5;
	public static final int[] COUNTS = { 3, 3, 2, 2, 1 };
	public static final float[] WEIGHTS = { 50, 28, 14, 6, 2 };
	public static final float[] PREMIUM_WEIGHTS = { 20, 28, 24, 18, 10 };
	public static final long[] BASE_AMOUNT = { 8, 5, 2, 1, 1 };
	public static final double[] VALUE = { 0.5, 2, 8, 32, 128 };

	private static final HashMap<String, ArrayList<CurrencyDef>> sets = new HashMap<>();

	public static boolean isBattlePass( String id ) {
		return id != null && id.startsWith( PREFIX );
	}

	private static String month6( String monthKey ) {
		String m = monthKey == null ? "" : monthKey;
		if (m.length() > 7) m = m.substring( 0, 7 );
		return m.replace( "-", "" );
	}

	private static long hash( String s ) {
		long h = 1125899906842597L;
		for (int i = 0; i < s.length(); i++) h = 31 * h + s.charAt( i );
		return h;
	}

	public static int rarityOf( String id ) {
		try {
			return Integer.parseInt( id.split( "_" )[2] );
		} catch (Exception e) {
			return 0;
		}
	}

	private static ArrayList<CurrencyDef> monthSet( String month6 ) {
		ArrayList<CurrencyDef> set = sets.get( month6 );
		if (set != null) return set;
		set = new ArrayList<>();
		Random.pushGenerator( hash( "bpset:" + month6 ) );
		try {
			HashSet<String> names = new HashSet<>();
			int total = 0;
			for (int c : COUNTS) total += c;
			int n = 0;
			for (int r = 0; r < RARITIES; r++) {
				for (int i = 0; i < COUNTS[r]; i++) {
					String name;
					int guard = 0;
					do {
						name = CurrencyMarket.randomName( r );
					} while (!names.add( name ) && guard++ < 50);
					float hue = (n * 360f / total + Random.Float() * 20f) % 360f;
					float sat = Math.min( 1f, 0.35f + 0.13f * r );
					double value = CurrencyMarket.TIER_BASE[r] * 2 * (0.9 + Random.Float() * 0.2);
					String id = PREFIX + month6 + "_" + r + "_" + i;
					set.add( new CurrencyDef( id ).name( name ).color( CurrencyMarket.hsvColor( hue, sat ) )
							.sprite( CurrencyMarket.TIER_SPRITE[r] ).value( value ).permanent( true ) );
					n++;
				}
			}
		} finally {
			Random.popGenerator();
		}
		sets.put( month6, set );
		return set;
	}

	public static void define( String id ) {
		if (!isBattlePass( id )) return;
		String[] p = id.split( "_" );
		if (p.length < 4) return;
		for (CurrencyDef d : monthSet( p[1] )) {
			if (d.id.equals( id )) {
				Currencies.define( d );
				return;
			}
		}
	}

	public static void defineOwned( Collection<String> ids ) {
		for (String id : new ArrayList<>( ids )) define( id );
	}

	public static ArrayList<String> idsFor( String monthKey ) {
		ArrayList<String> out = new ArrayList<>();
		for (CurrencyDef d : monthSet( month6( monthKey ) )) out.add( d.id );
		return out;
	}

	public static Item rewardAt( String monthKey, int index, boolean premium ) {
		String m = month6( monthKey );
		ArrayList<CurrencyDef> set = monthSet( m );
		Random.pushGenerator( hash( "bpclaim:" + m + ":" + index + ":" + premium ) );
		int rarity;
		int pick;
		try {
			rarity = Random.chances( premium ? PREMIUM_WEIGHTS : WEIGHTS );
			pick = Random.Int( COUNTS[rarity] );
		} finally {
			Random.popGenerator();
		}
		String id = PREFIX + m + "_" + rarity + "_" + pick;
		define( id );
		long amount = Math.max( 1, Math.round( BASE_AMOUNT[rarity] * (1 + index / 25000.0) * (premium ? 2 : 1) ) );
		amount = Math.max(amount, 32);
		return new CurrencyItem( id, BigInteger.valueOf( amount ) );
	}

	public static final float BONUS_CHANCE = 0.25f;

	public static Item bonusAt( String monthKey, int index, boolean premium ) {
		Random.pushGenerator( hash( "bpbonus:" + month6( monthKey ) + ":" + index + ":" + premium ) );
		boolean hit;
		try {
			hit = Random.Float() < BONUS_CHANCE;
		} finally {
			Random.popGenerator();
		}
		return hit ? rewardAt( monthKey, index, premium ) : null;
	}

	public static Item rewardAt( int index, boolean premium ) {
		return rewardAt( BattlePass.currentMonthKey(), index, premium );
	}

	public static void deliver( Item item ) {
		if (item == null) return;
		if (item instanceof CurrencyItem) {
			CurrencyItem c = (CurrencyItem) item;
			Currencies.add( c.currencyId, c.amount.multiply( c.quantity() ) );
		} else {
			item.collect();
		}
	}
}
