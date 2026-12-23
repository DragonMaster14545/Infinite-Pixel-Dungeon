package com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyDef;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyMarket;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Brew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeSet;

public class TypeMastery {

	public static final String PREFIX = "weaponmastery_";
	public static final int STAGE_LEVELS = 20;
	public static final int STAGES = 6;
	public static final long[] BASE_REWARD = { 20, 10, 5, 3, 1 };
	public static final int[] STAGE_COLORS = { 0xB0B0B0, 0x6FCF6F, 0x5FA8FF, 0xB070FF, 0xFFB030, 0xFF5050 };

	private static final String FILE = "typemastery.dat";

	public static class Entry {
		public int level = 1;
		public BigInteger into = BigInteger.ZERO;
		public TreeSet<Integer> claimed = new TreeSet<>();
	}

	private static HashMap<String, Entry> entries;

	private static void load() {
		if (entries != null) return;
		entries = new HashMap<>();
		try {
			if (FileUtils.fileExists( FILE )) {
				String data = FileUtils.bundleFromFile( FILE ).getString( "data" );
				for (String line : data.split( "\n" )) {
					String[] p = line.split( "\\|", -1 );
					if (p.length < 4) continue;
					try {
						Entry e = new Entry();
						e.level = Math.max( 1, Integer.parseInt( p[1] ) );
						e.into = new BigInteger( p[2] );
						if (!p[3].isEmpty()) for (String c : p[3].split( "," )) e.claimed.add( Integer.parseInt( c ) );
						entries.put( p[0], e );
					} catch (Exception ignored) {
					}
				}
			}
		} catch (Exception ignored) {
		}
	}

	public static void flush() {
		save();
	}

	private static void save() {
		try {
			StringBuilder sb = new StringBuilder();
			for (String k : entries.keySet()) {
				Entry e = entries.get( k );
				StringBuilder c = new StringBuilder();
				for (int l : e.claimed) c.append( c.length() == 0 ? "" : "," ).append( l );
				sb.append( k ).append( '|' ).append( e.level ).append( '|' ).append( e.into ).append( '|' ).append( c ).append( '\n' );
			}
			Bundle b = new Bundle();
			b.put( "data", sb.toString() );
			FileUtils.bundleToFile( FILE, b );
		} catch (Exception ignored) {
		}
	}

	public enum Cat { NONE, WEAPON, ARMOR, WAND, RING, ARTIFACT, CONSUMABLE }

	private static HashSet<Class<?>> consumables;

	public static boolean isConsumable( Class<?> cls ) {
		if (consumables == null) {
			consumables = new java.util.HashSet<>();
			Catalog[] cats = { Catalog.POTIONS, Catalog.SCROLLS, Catalog.SEEDS, Catalog.STONES, Catalog.FOOD, Catalog.EXOTIC_POTIONS,
					Catalog.EXOTIC_SCROLLS, Catalog.BOMBS, Catalog.BREWS_ELIXIRS, Catalog.SPELLS };
			for (Catalog c : cats) consumables.addAll( c.items() );
		}
		return consumables.contains( cls );
	}

	public static Cat category( Class<?> cls ) {
		if (cls == null) return Cat.NONE;
		if (MeleeWeapon.class.isAssignableFrom( cls )) return Cat.WEAPON;
		if (Armor.class.isAssignableFrom( cls )) return Cat.ARMOR;
		if (Wand.class.isAssignableFrom( cls )) return Cat.WAND;
		if (Ring.class.isAssignableFrom( cls )) return Cat.RING;
		if (Artifact.class.isAssignableFrom( cls )) return Cat.ARTIFACT;
		if (isConsumable( cls )) return Cat.CONSUMABLE;
		return Cat.NONE;
	}

	public static Entry entry( Class<?> cls ) {
		load();
		Entry e = entries.get( cls.getName() );
		if (e == null) {
			e = new Entry();
			entries.put( cls.getName(), e );
		}
		return e;
	}

	public static int level( Class<?> cls ) {
		return entry( cls ).level;
	}

	public static BigInteger into( Class<?> cls ) {
		return entry( cls ).into;
	}

	public static BigInteger need( int level ) {
		return BigInteger.valueOf( 10 + Math.round( Math.pow( 5.0 * level, 1.1 ) ) );
	}

	public static int stage( int level ) {
		return Math.min( STAGES - 1, Math.max( 0, (level - 1) / STAGE_LEVELS ) );
	}

	public static void addKill( Class<?> cls, long amount ) {
		addKillQuiet( cls, amount );
		save();
	}

	private static void addKillQuiet( Class<?> cls, long amount ) {
		Entry e = entry( cls );
		e.into = e.into.add( BigInteger.valueOf( amount ) );
		while (e.into.compareTo( need( e.level ) ) >= 0) {
			e.into = e.into.subtract( need( e.level ) );
			e.level++;
		}
	}

	public static void onKill() {
		if (Dungeon.hero == null || Dungeon.hero.belongings == null) return;
		boolean any = false;
		Object w = Dungeon.hero.belongings.attackingWeapon();
		if (w instanceof MeleeWeapon) {
			Class<?> cls = w.getClass();
			addKillQuiet( cls, 1 + TypeEnhance.killXpBonus( cls ) );
			any = true;
		}
		for (Item item : Dungeon.hero.belongings.getEquippedArray()) {
			if (item == null || item instanceof MeleeWeapon) continue;
			Cat c = category( item.getClass() );
			if (c == Cat.ARMOR || c == Cat.RING || c == Cat.ARTIFACT) {
				addKillQuiet( item.getClass(), 1 + GearEnhance.killXpBonus( item.getClass() ) );
				any = true;
			}
		}
		for (Wand wand : Dungeon.hero.belongings.getAllItems( Wand.class )) {
			addKillQuiet( wand.getClass(), 1 + GearEnhance.killXpBonus( wand.getClass() ) );
			any = true;
		}
		if (any) save();
	}

	public static int rarity( Class<?> cls ) {
		if (isConsumable( cls )) {
			if (Elixir.class.isAssignableFrom( cls )
					|| Brew.class.isAssignableFrom( cls )) return 3;
			if (ExoticPotion.class.isAssignableFrom( cls )
					|| ExoticScroll.class.isAssignableFrom( cls )
					|| Spell.class.isAssignableFrom( cls )) return 2;
			if (Bomb.class.isAssignableFrom( cls )) return 1;
			return 0;
		}
		try {
			Object o = cls.newInstance();
			if (o instanceof Weapon) return Math.max( 0, Math.min( 4, ((Weapon) o).tier - 1 ) );
			if (o instanceof Armor) return Math.max( 0, Math.min( 4, ((Armor) o).tier - 1 ) );
			if (o instanceof Artifact) return 3;
			if (o instanceof Wand || o instanceof Ring) return 1;
			return 0;
		} catch (Exception e) {
			return 0;
		}
	}

	public static String currencyId( Class<?> cls ) {
		return PREFIX + cls.getSimpleName().toLowerCase();
	}

	public static boolean isMastery( String id ) {
		return id != null && id.startsWith( PREFIX );
	}

	public static String weaponName( Class<?> cls ) {
		try {
			return Messages.titleCase( ((Item) cls.newInstance()).trueName() );
		} catch (Exception e) {
			return cls.getSimpleName();
		}
	}

	public static String define( Class<?> cls ) {
		String id = currencyId( cls );
		int r = rarity( cls );
		float hue = Math.abs( cls.getSimpleName().hashCode() % 360 );
		Currencies.define( new CurrencyDef( id ).name( weaponName( cls ) + " " + Messages.get( TypeMastery.class, "mark" ) )
				.color( CurrencyMarket.hsvColor( hue, Math.min( 1f, 0.35f + 0.13f * r ) ) )
				.sprite( CurrencyMarket.TIER_SPRITE[r] ).value( CurrencyMarket.TIER_BASE[r] * 1.5 ).permanent( true ) );
		return id;
	}

	public static ArrayList<Class<?>> weapons() {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (Class<?> c : Catalog.MELEE_WEAPONS.items()) out.add( c );
		for (Class<?> c : Catalog.ARMOR.items()) out.add( c );
		for (Class<?> c : Catalog.WANDS.items()) out.add( c );
		for (Class<?> c : Catalog.RINGS.items()) out.add( c );
		for (Class<?> c : Catalog.ARTIFACTS.items()) out.add( c );
		Catalog[] cats = { Catalog.POTIONS, Catalog.SCROLLS, Catalog.SEEDS, Catalog.STONES, Catalog.FOOD, Catalog.EXOTIC_POTIONS,
				Catalog.EXOTIC_SCROLLS, Catalog.BOMBS, Catalog.BREWS_ELIXIRS, Catalog.SPELLS };
		for (Catalog c : cats) for (Class<?> k : c.items()) out.add( k );
		return out;
	}

	public static boolean isMastered( Class<?> cls ) {
		return category( cls ) != Cat.NONE;
	}

	public static void defineOwned( Collection<String> ids ) {
		ArrayList<Class<?>> all = null;
		for (String id : new ArrayList<>( ids )) {
			if (id == null || !id.startsWith( PREFIX )) continue;
			if (all == null) all = weapons();
			for (Class<?> c : all) {
				if (currencyId( c ).equals( id )) {
					define( c );
					break;
				}
			}
		}
	}

	public static BigInteger reward( Class<?> cls, int level ) {
		return BigInteger.valueOf( BASE_REWARD[rarity( cls )] * (stage( level ) + 1) );
	}

	public static boolean claimable( Class<?> cls, int level ) {
		Entry e = entry( cls );
		return level >= 1 && level <= e.level && !e.claimed.contains( level );
	}

	public static boolean claimed( Class<?> cls, int level ) {
		return entry( cls ).claimed.contains( level );
	}

	public static boolean claim( Class<?> cls, int level ) {
		if (!claimable( cls, level )) return false;
		String id = define( cls );
		Currencies.add( id, reward( cls, level ) );
		entry( cls ).claimed.add( level );
		save();
		return true;
	}
}
