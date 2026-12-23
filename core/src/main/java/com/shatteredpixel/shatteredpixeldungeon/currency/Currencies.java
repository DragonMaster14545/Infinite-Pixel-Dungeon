package com.shatteredpixel.shatteredpixeldungeon.currency;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.TreeSet;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.RubyBank;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.BagQol;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.GearEnhance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeEnhance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

public class Currencies {

	public static final String GOLD = "gold";
	public static final String ENERGY = "energy";
	public static final String RUBY = "ruby";

	public static final String[] BUILTIN = { GOLD, ENERGY, RUBY };

	private static final String FILE = "currencies.dat";
	private static final String IDS = "ids";
	private static final String VALUE = "value_";

	private static final HashMap<String, CurrencyDef> defs = new HashMap<>();
	private static final HashMap<String, BigInteger> run = new HashMap<>();
	private static HashMap<String, BigInteger> permanent = null;

	public static CurrencyDef define( CurrencyDef def ) {
		defs.put( def.id, def );
		return def;
	}

	private static final LinkedHashSet<String> customPerm = new LinkedHashSet<>();
	private static final LinkedHashSet<String> customRun = new LinkedHashSet<>();

	public static CurrencyDef defineCustom( CurrencyDef def ) {
		define( def );
		if (def.permanent) {
			customPerm.add( def.id );
			if (permanent != null) savePermanent();
		} else {
			customRun.add( def.id );
		}
		return def;
	}

	private static void storeDef( Bundle bundle, String prefix, String id ) {
		CurrencyDef d = defs.get( id );
		if (d == null) return;
		bundle.put( prefix + "name_" + id, d.name == null ? "" : d.name );
		bundle.put( prefix + "color_" + id, d.color );
		bundle.put( prefix + "sprite_" + id, d.sprite );
		bundle.put( prefix + "value_" + id, Double.toString( d.value ) );
	}

	private static CurrencyDef restoreDef( Bundle bundle, String prefix, String id, boolean perm ) {
		CurrencyDef d = new CurrencyDef( id ).permanent( perm );
		String n = bundle.contains( prefix + "name_" + id ) ? bundle.getString( prefix + "name_" + id ) : "";
		if (n != null && !n.isEmpty()) d.name( n );
		if (bundle.contains( prefix + "color_" + id )) d.color( bundle.getInt( prefix + "color_" + id ) );
		if (bundle.contains( prefix + "sprite_" + id )) d.sprite( bundle.getInt( prefix + "sprite_" + id ) );
		try {
			if (bundle.contains( prefix + "value_" + id )) d.value( Double.parseDouble( bundle.getString( prefix + "value_" + id ) ) );
		} catch (NumberFormatException e) {
			d.value( 0 );
		}
		return d;
	}

	public static CurrencyDef define( String id ) {
		return define( new CurrencyDef( id ) );
	}

	//elite currency for the entire life
	static {
		define( new CurrencyDef( "elite_coin" ).name( "Elite Coin" ).color( 0xFF3DFF ).sprite( ItemSpriteSheet.ANKH ).permanent( true ).value( 250 ) );
	}

	public static CurrencyDef def( String id ) {
		ensureLoaded();
		return defs.get( id );
	}

	public static boolean isBuiltin( String id ) {
		return GOLD.equals( id ) || ENERGY.equals( id ) || RUBY.equals( id );
	}

	public static void ensureLoaded() {
		perm();
		if (Dungeon.hero != null) CurrencyMarket.ensure();
	}

	public static int defaultColor( String id ) {
		int h = Math.abs( id.hashCode() % 360 );
		float hue = h / 60f;
		int i = (int) hue;
		float f = hue - i;
		float q = 1f - 0.7f * f;
		float t = 1f - 0.7f * (1f - f);
		float p = 0.3f;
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

	public static String displayName( String id ) {
		ensureLoaded();
		String key = "currency_" + id;
		String text = Messages.get( Currencies.class, key );
		if (text != null && !text.equals( Messages.NO_TEXT_FOUND )) return text;
		CurrencyDef d = defs.get( id );
		if (d != null && d.name != null) return d.name;
		return Messages.titleCase( id.replace( '_', ' ' ) );
	}

	public static int color( String id ) {
		if (GOLD.equals( id )) return 0xFFD700;
		if (ENERGY.equals( id )) return 0x44CCFF;
		if (RUBY.equals( id )) return 0xFF3355;
		ensureLoaded();
		CurrencyDef d = defs.get( id );
		return d != null ? d.color : defaultColor( id );
	}

	public static int sprite( String id ) {
		ensureLoaded();
		CurrencyDef d = defs.get( id );
		return d != null ? d.sprite : ItemSpriteSheet.GOLD;
	}

	private static HashMap<String, BigInteger> perm() {
		boolean fresh = permanent == null;
		if (fresh) {
			permanent = new HashMap<>();
			try {
				if (FileUtils.fileExists( FILE )) {
					Bundle bundle = FileUtils.bundleFromFile( FILE );
					String[] ids = bundle.getStringArray( IDS );
					if (ids != null) {
						for (String id : ids) {
							permanent.put( id, Big.getBig( bundle, VALUE + id ) );
						}
					}
				}
			} catch (Exception e) {
				permanent = new HashMap<>();
			}
		}
		if (fresh) {
			RunReward.load();
			MobCurrency.load();
			MobCurrency.recover( permanent.keySet() );
			BattlePassCurrencies.defineOwned( permanent.keySet() );
			TypeMastery.defineOwned( permanent.keySet() );
			restoreCustomPerm();
		}
		return permanent;
	}

	private static void restoreCustomPerm() {
		customPerm.clear();
		try {
			if (!FileUtils.fileExists( FILE )) return;
			Bundle bundle = FileUtils.bundleFromFile( FILE );
			String[] list = bundle.contains( "custom_ids" ) ? bundle.getStringArray( "custom_ids" ) : null;
			if (list == null) return;
			for (String id : list) {
				if (id == null || id.isEmpty() || isBuiltin( id )) continue;
				customPerm.add( id );
				if (!defs.containsKey( id )) define( restoreDef( bundle, "cdef_", id, true ) );
			}
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static void savePermanent() {
		HashMap<String, BigInteger> p = perm();
		Bundle bundle = new Bundle();
		ArrayList<String> ids = new ArrayList<>();
		for (Map.Entry<String, BigInteger> e : p.entrySet()) {
			if (e.getValue().signum() > 0) {
				ids.add( e.getKey() );
				Big.put( bundle, VALUE + e.getKey(), e.getValue() );
			}
		}
		bundle.put( IDS, ids.toArray( new String[0] ) );
		ArrayList<String> custom = new ArrayList<>();
		for (String id : customPerm) {
			if (defs.containsKey( id )) {
				custom.add( id );
				storeDef( bundle, "cdef_", id );
			}
		}
		bundle.put( "custom_ids", custom.toArray( new String[0] ) );
		try {
			FileUtils.bundleToFile( FILE, bundle );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public static boolean isPermanent( String id ) {
		ensureLoaded();
		if (isBuiltin( id )) return RUBY.equals( id );
		CurrencyDef d = defs.get( id );
		if (d != null) return d.permanent;
		return perm().containsKey( id );
	}

	public static BigInteger get( String id ) {
		if (GOLD.equals( id )) return Dungeon.gold;
		if (ENERGY.equals( id )) return Dungeon.energy;
		if (RUBY.equals( id )) return RubyBank.get();
		BigInteger v = isPermanent( id ) ? perm().get( id ) : run.get( id );
		return v == null ? BigInteger.ZERO : v;
	}

	public static void set( String id, BigInteger value ) {
		BigInteger v = value == null || value.signum() < 0 ? BigInteger.ZERO : value;
		boolean logged = !isBuiltinTemp( id ) && !CurrencyLog.muted();
		BigInteger before = logged ? get( id ) : null;
		if (GOLD.equals( id )) {
			Dungeon.gold = v;
		} else if (ENERGY.equals( id )) {
			Dungeon.energy = v;
		} else if (RUBY.equals( id )) {
			RubyBank.set( v );
		} else if (isPermanent( id )) {
			perm().put( id, v );
			savePermanent();
		} else if (v.signum() == 0) {
			run.remove( id );
		} else {
			run.put( id, v );
		}
		if (logged) logChange( id, before, v );
	}

	private static boolean isBuiltinTemp( String id ) {
		return GOLD.equals( id ) || ENERGY.equals( id );
	}

	private static void logChange( String id, BigInteger before, BigInteger after ) {
		BigInteger d = after.subtract( before );
		if (d.signum() != 0) CurrencyLog.add( d.signum() > 0 ? "earn" : "spend", id, d.abs(), null );
	}

	public static void add( String id, BigInteger amount ) {
		if (amount == null || amount.signum() == 0) return;
		set( id, get( id ).add( amount ) );
	}

	public static boolean canAfford( String id, BigInteger cost ) {
		return get( id ).compareTo( cost ) >= 0;
	}

	public static boolean spend( String id, BigInteger cost ) {
		if (cost == null || cost.signum() <= 0) return true;
		if (!canAfford( id, cost )) return false;
		set( id, get( id ).subtract( cost ) );
		return true;
	}

	public static String fmt( String id, BigInteger amount ) {
		return Big.fmt( amount ) + " " + displayName( id );
	}

	public static ArrayList<String> ids( boolean includeBuiltin, boolean includeZero ) {
		ensureLoaded();
		TreeSet<String> set = new TreeSet<>();
		for (String id : defs.keySet()) set.add( id );
		for (String id : run.keySet()) set.add( id );
		for (String id : perm().keySet()) set.add( id );
		ArrayList<String> out = new ArrayList<>();
		if (includeBuiltin) out.addAll( Arrays.asList( BUILTIN ) );
		for (String id : set) {
			if (isBuiltin( id )) continue;
			if (includeZero || get( id ).signum() > 0) out.add( id );
		}
		return out;
	}

	public static void storeRun( Bundle bundle ) {
		TypeEnhance.store( bundle );
		GearEnhance.store( bundle );
		BagQol.store( bundle );
		ArrayList<String> ids = new ArrayList<>();
		for (Map.Entry<String, BigInteger> e : run.entrySet()) {
			if (e.getValue().signum() > 0) {
				ids.add( e.getKey() );
				Big.put( bundle, "cur_value_" + e.getKey(), e.getValue() );
			}
		}
		bundle.put( "cur_ids", ids.toArray( new String[0] ) );
		ArrayList<String> custom = new ArrayList<>();
		for (String id : ids) {
			if (customRun.contains( id ) && defs.containsKey( id )) {
				custom.add( id );
				storeDef( bundle, "rdef_", id );
			}
		}
		bundle.put( "cur_custom", custom.toArray( new String[0] ) );
		CurrencyMarket.store( bundle );
		StockMarket.storeRun( bundle );
	}

	public static void restoreRun( Bundle bundle ) {
		run.clear();
		customRun.clear();
		TypeEnhance.restore( bundle );
		GearEnhance.restore( bundle );
		BagQol.restore( bundle );
		CurrencyMarket.reset();
		CurrencyMarket.restore( bundle );
		StockMarket.restoreRun( bundle );
		String[] customIds = bundle.contains( "cur_custom" ) ? bundle.getStringArray( "cur_custom" ) : null;
		if (customIds != null) {
			for (String id : customIds) {
				if (id == null || id.isEmpty() || isBuiltin( id )) continue;
				customRun.add( id );
				if (!defs.containsKey( id )) define( restoreDef( bundle, "rdef_", id, false ) );
			}
		}
		String[] ids = bundle.contains( "cur_ids" ) ? bundle.getStringArray( "cur_ids" ) : null;
		if (ids == null) return;
		for (String id : ids) {
			BigInteger v = Big.getBig( bundle, "cur_value_" + id );
			if (v.signum() > 0) run.put( id, v );
		}
	}

	public static void resetRun() {
		run.clear();
		customRun.clear();
		TypeEnhance.reset();
		GearEnhance.reset();
		BagQol.reset();
		CurrencyMarket.reset();
		StockMarket.resetRun();
	}

	public static void forget( String id ) {
		if (isBuiltin( id )) return;
		HashMap<String, BigInteger> p = perm();
		defs.remove( id );
		customPerm.remove( id );
		customRun.remove( id );
		run.remove( id );
		p.remove( id );
		savePermanent();
	}

	public static void reloadPermanent() {
		permanent = null;
	}
}
