package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyMarket;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.utils.Bundle;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class BagQol {

	public static final int SORT_CATEGORY = 0;
	public static final int SORT_TIER = 1;
	public static final int SORT_VALUE = 2;
	public static final int SORT_MODES = 3;

	public static final int FILTER_ALL = 0;
	public static final int FILTER_COUNT = 10;
	public static final int FILTER_LOCKED = 8;
	public static final int FILTER_NEW = 9;

	public static String query = "";
	public static int filter = FILTER_ALL;
	public static int sortMode = SORT_CATEGORY;
	public static boolean autoSort = false;

	private static final HashMap<String, Integer> pages = new HashMap<>();
	private static HashMap<String, Integer> levels = new HashMap<>();

	public static String key( Bag bag ) {
		return bag.getClass().getName();
	}

	public static int page( Bag bag ) {
		Integer p = pages.get( key( bag ) );
		return p == null ? 0 : p;
	}

	public static void setPage( Bag bag, int page ) {
		pages.put( key( bag ), page );
	}

	public static boolean active() {
		return !query.isEmpty() || filter != FILTER_ALL;
	}

	public static void clearFilters() {
		query = "";
		filter = FILTER_ALL;
		pages.clear();
	}

	public static int group( Item item ) {
		if (item instanceof Weapon) return 1;
		if (item instanceof Armor) return 2;
		if (item instanceof Potion) return 3;
		if (item instanceof Scroll) return 4;
		if (item instanceof Wand || item instanceof Ring || item instanceof Artifact) return 5;
		if (item instanceof Food) return 6;
		return 7;
	}

	private static int sortGroup( Item item ) {
		if (item instanceof Bag) return -1;
		if (item instanceof Weapon) return 0;
		if (item instanceof Armor) return 1;
		if (item instanceof Wand) return 2;
		if (item instanceof Ring) return 3;
		if (item instanceof Artifact) return 4;
		if (item instanceof Potion) return 5;
		if (item instanceof Scroll) return 6;
		if (item instanceof Food) return 7;
		return 8;
	}

	public static boolean matches( Item item ) {
		if (item == null) return false;
		if (!query.isEmpty() && !item.name().toLowerCase().contains( query.toLowerCase() )) return false;
		switch (filter) {
			case FILTER_ALL:
				return true;
			case FILTER_LOCKED:
				return item.locked;
			case FILTER_NEW:
				return item.fresh;
			default:
				return group( item ) == filter;
		}
	}

	private static int tierOf( Item item ) {
		if (item instanceof Weapon) return ((Weapon) item).tier();
		if (item instanceof Armor) return ((Armor) item).tier();
		return 0;
	}

	public static void sort( Bag bag, final int mode ) {
		Collections.sort( bag.items, new Comparator<Item>() {
			@Override
			public int compare( Item a, Item b ) {
				int ga = sortGroup( a ), gb = sortGroup( b );
				if (mode == SORT_CATEGORY) {
					if (ga != gb) return ga - gb;
					return a.name().compareToIgnoreCase( b.name() );
				}
				if (ga == -1 || gb == -1) return ga - gb;
				if (mode == SORT_TIER) {
					int t = tierOf( b ) - tierOf( a );
					if (t != 0) return t;
					int l = b.level().compareTo( a.level() );
					if (l != 0) return l;
					if (ga != gb) return ga - gb;
					return a.name().compareToIgnoreCase( b.name() );
				}
				int v = b.value().compareTo( a.value() );
				if (v != 0) return v;
				if (ga != gb) return ga - gb;
				return a.name().compareToIgnoreCase( b.name() );
			}
		} );
	}

	public static void sortAll( int mode ) {
		sortMode = mode;
		if (Dungeon.hero == null) return;
		for (Bag b : allBags() ) sort( b, mode );
	}

	public static ArrayList<Bag> allBags() {
		ArrayList<Bag> out = new ArrayList<>();
		Belongings stuff = Dungeon.hero.belongings;
		out.add( stuff.backpack );
		for (Bag b : stuff.getBags()) {
			if (b != null && b != stuff.backpack) out.add( b );
		}
		return out;
	}

	public static void onCollected( Item item, Bag container ) {
		if (Dungeon.hero == null || Dungeon.level == null || Actor.now() < 1f) return;
		item.fresh = true;
		if (autoSort && container != null) sort( container, sortMode );
	}

	public static int level( Bag bag ) {
		Integer l = levels.get( key( bag ) );
		return l == null ? 0 : l;
	}

	public static int step( Bag bag ) {
		return bag instanceof Belongings.Backpack ? 5 : 2;
	}

	public static int extra( Bag bag ) {
		return level( bag ) * step( bag );
	}

	public static int cap( Bag bag ) {
		return bag.capacity() + extra( bag );
	}

	public static BigInteger goldCost( Bag bag ) {
		double base = bag instanceof Belongings.Backpack ? 25 : 15;
		double mult = base * Math.pow( level( bag ) + 1, 1.5 );
		BigInteger scale = CurrencyMarket.scale();
		return new BigDecimal( scale ).multiply( BigDecimal.valueOf( mult ) ).toBigInteger().max( BigInteger.ONE );
	}

	public static void upgrade( Bag bag ) {
		levels.put( key( bag ), level( bag ) + 1 );
	}

	public static void reset() {
		levels = new HashMap<>();
		autoSort = false;
		sortMode = SORT_CATEGORY;
		pages.clear();
		query = "";
		filter = FILTER_ALL;
	}

	public static void store( Bundle bundle ) {
		StringBuilder sb = new StringBuilder();
		for (String k : levels.keySet()) sb.append( k ).append( '|' ).append( levels.get( k ) ).append( '\n' );
		bundle.put( "bagqol_levels", sb.toString() );
		bundle.put( "bagqol_auto", autoSort );
		bundle.put( "bagqol_sort", sortMode );
	}

	public static void restore( Bundle bundle ) {
		levels = new HashMap<>();
		pages.clear();
		query = "";
		filter = FILTER_ALL;
		if (bundle.contains( "bagqol_levels" )) {
			for (String line : bundle.getString( "bagqol_levels" ).split( "\n" )) {
				String[] p = line.split( "\\|" );
				if (p.length < 2) continue;
				try {
					levels.put( p[0], Integer.parseInt( p[1] ) );
				} catch (Exception ignored) {
				}
			}
		}
		autoSort = bundle.contains( "bagqol_auto" ) && bundle.getBoolean( "bagqol_auto" );
		sortMode = bundle.contains( "bagqol_sort" ) ? bundle.getInt( "bagqol_sort" ) : SORT_CATEGORY;
	}
}
