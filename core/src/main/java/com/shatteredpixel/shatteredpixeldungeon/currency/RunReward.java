package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

public class RunReward {

	public static final int DAILY = 0;
	public static final int WEEKLY = 1;
	public static final int MONTHLY = 2;

	public static final String[] KIND_KEY = { "daily", "weekly", "monthly" };
	public static final String[] KIND_CODE = { "d", "w", "m" };

	public static final float[][] KIND_CHANCE = {
		{ 70f, 22f, 6f, 1.8f, 0.2f },
		{ 30f, 38f, 22f, 8f, 2f },
		{ 5f, 15f, 35f, 30f, 15f }
	};

	public static final int MAX_NAME = 20;
	public static final int[] TIER_AMOUNT = { 500, 100, 25, 7, 2 };
	public static final int[] TIER_COLOR = { 0xB8B8B8, 0x4FD04F, 0x4F8FFF, 0xB04FFF, 0xFFA500 };

	private static final String FILE = "rewards.dat";
	private static final String IDS = "ids";
	private static final String CLAIMED = "claimed";
	private static final String NAME = "name_";
	private static final String TIER = "tier_";
	private static final String VALUE = "value_";
	private static final String HUE = "hue_";

	private static final ArrayList<String> ids = new ArrayList<>();
	private static final ArrayList<String> names = new ArrayList<>();
	private static final ArrayList<Integer> tiers = new ArrayList<>();
	private static final ArrayList<Double> values = new ArrayList<>();
	private static final ArrayList<Integer> colors = new ArrayList<>();
	private static final ArrayList<Integer> kinds = new ArrayList<>();
	private static final ArrayList<Long> stamps = new ArrayList<>();
	private static final HashSet<String> claimed = new HashSet<>();
	private static boolean loading = false;
	private static String lastMessage = null;

	public static String last() {
		return lastMessage;
	}

	public static void load() {
		if (loading) return;
		loading = true;
		try {
			ids.clear();
			names.clear();
			tiers.clear();
			values.clear();
			colors.clear();
			kinds.clear();
			stamps.clear();
			claimed.clear();
			if (FileUtils.fileExists( FILE )) {
				Bundle b = FileUtils.bundleFromFile( FILE );
				String[] list = b.getStringArray( IDS );
				if (list != null) {
					for (String id : list) {
						ids.add( id );
						names.add( b.getString( NAME + id ) );
						tiers.add( b.getInt( TIER + id ) );
						values.add( Double.parseDouble( b.getString( VALUE + id ) ) );
						colors.add( b.getInt( HUE + id ) );
						kinds.add( b.contains( "kind_" + id ) ? b.getInt( "kind_" + id ) : -1 );
						stamps.add( b.contains( "date_" + id ) ? Long.parseLong( b.getString( "date_" + id ) ) : 0L );
					}
				}
				String[] cl = b.getStringArray( CLAIMED );
				if (cl != null) for (String c : cl) claimed.add( c );
			}
		} catch (Exception e) {
			ids.clear();
			names.clear();
			tiers.clear();
			values.clear();
			colors.clear();
			kinds.clear();
			stamps.clear();
		}
		for (int i = 0; i < ids.size(); i++) define( i );
		loading = false;
	}

	private static void define( int i ) {
		int tier = tiers.get( i );
		Currencies.define( new CurrencyDef( ids.get( i ) ).name( names.get( i ) ).color( colors.get( i ) )
				.sprite( CurrencyMarket.TIER_SPRITE[tier] ).permanent( true ).value( values.get( i ) ) );
	}

	private static void save() {
		Bundle b = new Bundle();
		b.put( IDS, ids.toArray( new String[0] ) );
		b.put( CLAIMED, claimed.toArray( new String[0] ) );
		for (int i = 0; i < ids.size(); i++) {
			String id = ids.get( i );
			b.put( NAME + id, names.get( i ) );
			b.put( TIER + id, tiers.get( i ) );
			b.put( VALUE + id, Double.toString( values.get( i ) ) );
			b.put( HUE + id, colors.get( i ) );
			b.put( "kind_" + id, kinds.get( i ) );
			b.put( "date_" + id, Long.toString( stamps.get( i ) ) );
		}
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public static void onSubmit( boolean win ) {
		if (!win) return;
		if (Dungeon.daily && !Dungeon.dailyReplay) grant( DAILY, Dungeon.seed );
		if (Dungeon.weekly && !Dungeon.weeklyReplay) grant( WEEKLY, Dungeon.seed );
		if (Dungeon.monthly && !Dungeon.monthlyReplay) grant( MONTHLY, Dungeon.seed );
	}

	public static final String BLACK_MIMIC_ID = "reward_black_mimic";
	public static final int BLACK_MIMIC_TIER = 3;

	public static void grantBoss( String id, String name, int tier, long amount ) {
		Currencies.reloadPermanent();
		Currencies.ids( false, true );
		if (!ids.contains( id )) {
			ids.add( id );
			names.add( name );
			tiers.add( tier );
			values.add( CurrencyMarket.TIER_BASE[tier] );
			colors.add( TIER_COLOR[tier] );
			kinds.add( -1 );
			stamps.add( System.currentTimeMillis() );
			define( ids.size() - 1 );
			save();
		}
		BigInteger a = BigInteger.valueOf( Math.max( 1, amount ) );
		Currencies.add( id, a );
		lastMessage = Messages.get( RunReward.class, "boss_granted", Currencies.fmt( id, a ) );
		GLog.p( lastMessage );
	}

	public static String grant( int kind, long periodSeed ) {
		Currencies.reloadPermanent();
		Currencies.ids( false, true );
		String claimKey = KIND_CODE[kind] + ":" + periodSeed;
		if (claimed.contains( claimKey )) return null;

		int tier;
		double rel;
		String name;
		int color;
		Random.pushGenerator( periodSeed * 131L + kind * 7919L + 17L );
		try {
			tier = Random.chances( KIND_CHANCE[kind] );
			rel = CurrencyMarket.TIER_BASE[tier] * (0.8 + Random.Float() * 0.45);
			name = CurrencyMarket.randomName( tier );
			float hue = Random.Float() * 360f;
			float sat = Math.min( 1f, 0.35f + 0.13f * tier );
			color = CurrencyMarket.hsvColor( hue, sat );
		} finally {
			Random.popGenerator();
		}

		String id = "rw_" + KIND_CODE[kind] + "_" + Long.toString( Math.abs( periodSeed ), 36 );
		if (ids.contains( id )) {
			claimed.add( claimKey );
			save();
			return null;
		}

		ids.add( id );
		names.add( name );
		tiers.add( tier );
		values.add( rel );
		colors.add( color );
		kinds.add( kind );
		stamps.add( System.currentTimeMillis() );
		claimed.add( claimKey );
		define( ids.size() - 1 );

		double jitter = 0.8 + Math.random() * 0.45;
		BigInteger amount = BigInteger.valueOf( Math.max( 1, Math.round( TIER_AMOUNT[tier] * jitter ) ) );
		save();
		Currencies.add( id, amount );

		lastMessage = Messages.get( RunReward.class, "granted", Messages.get( RunReward.class, KIND_KEY[kind] ),
				Currencies.fmt( id, amount ), Messages.get( RunReward.class, "tier_" + tier ) );
		GLog.p( lastMessage );
		return id;
	}

	public static boolean importDef( String id, String name, int tier, double value, int color, int kind, long stamp ) {
		ensure();
		if (id == null || id.isEmpty() || ids.contains( id )) return false;
		if (tier < 0 || tier >= CurrencyMarket.TIER_SPRITE.length) return false;
		ids.add( id );
		names.add( name == null || name.isEmpty() ? id : name );
		tiers.add( tier );
		values.add( value );
		colors.add( color & 0xFFFFFF );
		kinds.add( kind );
		stamps.add( stamp );
		define( ids.size() - 1 );
		save();
		return true;
	}

	public static int kindOf( String id ) {
		ensure();
		int i = ids.indexOf( id );
		return i < 0 ? -1 : kinds.get( i );
	}

	public static long stampOf( String id ) {
		ensure();
		int i = ids.indexOf( id );
		return i < 0 ? 0L : stamps.get( i );
	}

	public static double valueOf( String id ) {
		ensure();
		int i = ids.indexOf( id );
		return i < 0 ? 0 : values.get( i );
	}

	private static void ensure() {
		Currencies.ensureLoaded();
	}

	public static boolean isReward( String id ) {
		ensure();
		return ids.contains( id );
	}

	public static String nameOf( String id ) {
		ensure();
		int i = ids.indexOf( id );
		return i < 0 ? null : names.get( i );
	}

	public static String nounOf( String id ) {
		int t = tierOf( id );
		return t < 0 ? "" : CurrencyMarket.TIER_NOUN[t];
	}

	public static String prefixOf( String id ) {
		String name = nameOf( id );
		if (name == null) return "";
		String noun = nounOf( id );
		if (!noun.isEmpty() && name.endsWith( " " + noun )) {
			return name.substring( 0, name.length() - noun.length() - 1 );
		}
		return name;
	}

	public static boolean rename( String id, String prefix ) {
		ensure();
		int i = ids.indexOf( id );
		if (i < 0 || prefix == null) return false;
		String clean = prefix.replaceAll( "[\\r\\n\\t]", " " ).trim();
		if (clean.isEmpty() || clean.length() > MAX_NAME) return false;
		String noun = nounOf( id );
		String old = names.get( i );
		names.set( i, noun.isEmpty() ? clean : clean + " " + noun );
		define( i );
		save();
		CurrencyLog.add( "rename", id, BigInteger.ZERO, old );
		return true;
	}

	public static boolean remove( String id ) {
		ensure();
		int i = ids.indexOf( id );
		if (i < 0 || Currencies.get( id ).signum() > 0) return false;
		CurrencyLog.add( "remove", id, BigInteger.ZERO, null );
		ids.remove( i );
		names.remove( i );
		tiers.remove( i );
		values.remove( i );
		colors.remove( i );
		kinds.remove( i );
		stamps.remove( i );
		save();
		Currencies.forget( id );
		return true;
	}

	public static int tierOf( String id ) {
		ensure();
		for (int i = 0; i < ids.size(); i++) if (ids.get( i ).equals( id )) return tiers.get( i );
		return -1;
	}

	public static int tierColor( int tier ) {
		return tier < 0 ? 0xFFFFFF : TIER_COLOR[tier];
	}
}
