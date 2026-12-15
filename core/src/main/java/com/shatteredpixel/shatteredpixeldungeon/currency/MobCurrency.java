package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BlackMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.CurrencyItem;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class MobCurrency {

	public static final String PREFIX = "mob_";
	public static final float DROP_CHANCE = 0.07f;
	public static final double VALUE_BASE = 0.25;
	public static final double VALUE_PER_ROOT = 0.25;
	public static final double VALUE_MAX = 64;
	public static final double FALLBACK_VALUE = 0.5;

	private static final String FILE = "mobcurrency.dat";
	private static final String IDS = "ids";
	private static final String NAME = "name_";
	private static final String COLOR = "color_";
	private static final String VALUE = "value_";

	private static final ArrayList<String> ids = new ArrayList<>();
	private static final HashMap<String, String> names = new HashMap<>();
	private static final HashMap<String, Integer> colors = new HashMap<>();
	private static final HashMap<String, Double> values = new HashMap<>();

	public static boolean isMob( String id ) {
		return id != null && id.startsWith( PREFIX );
	}

	public static String idOf( Mob mob ) {
		String n = mob.getClass().getName();
		n = n.substring( n.lastIndexOf( '.' ) + 1 ).replace( '$', '_' );
		return PREFIX + n.toLowerCase( Locale.ROOT );
	}

	public static void load() {
		ids.clear();
		names.clear();
		colors.clear();
		values.clear();
		try {
			if (FileUtils.fileExists( FILE )) {
				Bundle b = FileUtils.bundleFromFile( FILE );
				String[] list = b.getStringArray( IDS );
				if (list != null) {
					for (String id : list) {
						try {
							String nm = b.getString( NAME + id );
							int col = b.getInt( COLOR + id );
							double val = Double.parseDouble( b.getString( VALUE + id ) );
							names.put( id, nm );
							colors.put( id, col );
							values.put( id, val );
							ids.add( id );
						} catch (Exception skip) {
							names.remove( id );
							colors.remove( id );
							values.remove( id );
						}
					}
				}
			}
		} catch (Exception e) {
			ids.clear();
			names.clear();
			colors.clear();
			values.clear();
		}
		for (String id : ids) define( id );
	}

	private static void save() {
		Bundle b = new Bundle();
		b.put( IDS, ids.toArray( new String[0] ) );
		for (String id : ids) {
			b.put( NAME + id, names.get( id ) );
			b.put( COLOR + id, colors.get( id ) );
			b.put( VALUE + id, Double.toString( values.get( id ) ) );
		}
		try {
			FileUtils.bundleToFile( FILE, b );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static int spriteFor( double value ) {
		int tier = value < 0.5 ? 0 : value < 1.5 ? 1 : value < 4 ? 2 : value < 10 ? 3 : 4;
		return CurrencyMarket.TIER_SPRITE[tier];
	}

	private static void define( String id ) {
		Currencies.define( new CurrencyDef( id ).name( names.get( id ) ).color( colors.get( id ) )
				.sprite( spriteFor( values.get( id ) ) ).permanent( true ).value( values.get( id ) ) );
	}

	private static double baseValue( Mob mob ) {
		try {
			Mob fresh = mob.getClass().getDeclaredConstructor().newInstance();
			double root = Math.sqrt( Math.max( 0, fresh.EXP.doubleValue() ) );
			return Math.min( VALUE_MAX, VALUE_BASE + VALUE_PER_ROOT * root );
		} catch (Throwable t) {
			return FALLBACK_VALUE;
		}
	}

	private static Mob instantiate( String id ) {
		if (!isMob( id )) return null;
		StringBuilder sb = new StringBuilder();
		for (String part : id.substring( PREFIX.length() ).split( "_" )) {
			if (part.isEmpty()) continue;
			sb.append( Character.toUpperCase( part.charAt( 0 ) ) ).append( part.substring( 1 ) );
		}
		try {
			Class<?> c = Class.forName( "com.shatteredpixel.shatteredpixeldungeon.actors.mobs." + sb );
			return (Mob) c.getDeclaredConstructor().newInstance();
		} catch (Throwable t) {
			return null;
		}
	}

	public static void recover( java.util.Collection<String> held ) {
		boolean changed = false;
		for (String id : new ArrayList<>( held )) {
			if (!isMob( id ) || names.containsKey( id )) continue;
			Mob mob = instantiate( id );
			String label;
			double value;
			if (mob != null) {
				label = Messages.capitalize( mob.name() );
				value = baseValue( mob );
			} else {
				label = Messages.titleCase( id.substring( PREFIX.length() ).replace( '_', ' ' ) );
				value = FALLBACK_VALUE;
			}
			float hue = (Math.abs( id.hashCode() ) % 360);
			names.put( id, Messages.get( MobCurrency.class, "name", label ) );
			colors.put( id, CurrencyMarket.hsvColor( hue, 0.6f ) );
			values.put( id, value );
			ids.add( id );
			define( id );
			changed = true;
		}
		if (changed) save();
	}

	private static String ensure( Mob mob ) {
		Currencies.ensureLoaded();
		String id = idOf( mob );
		if (names.containsKey( id )) return id;
		float hue = (Math.abs( id.hashCode() ) % 360);
		names.put( id, Messages.get( MobCurrency.class, "name", Messages.capitalize(mob.name()) ) );
		colors.put( id, CurrencyMarket.hsvColor( hue, 0.6f ) );
		values.put( id, baseValue( mob ) );
		ids.add( id );
		define( id );
		save();
		return id;
	}

	public static void onMobDeath( Mob mob ) {
		if (mob == null || Dungeon.level == null) return;
		if (mob instanceof BlackMimic) return;
		if (mob.alignment != Char.Alignment.ENEMY) return;
		if (Random.Float() >= DROP_CHANCE) return;
		String id = ensure( mob );
		Dungeon.level.drop( new CurrencyItem( id, BigInteger.ONE ), mob.pos ).sprite.drop();
	}
}
