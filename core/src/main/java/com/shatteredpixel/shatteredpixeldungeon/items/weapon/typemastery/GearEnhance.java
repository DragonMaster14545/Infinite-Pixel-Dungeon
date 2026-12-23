package com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery;

import com.shatteredpixel.shatteredpixeldungeon.BattlePass;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import java.math.BigInteger;
import java.util.HashMap;

public class GearEnhance {

	public static final String[] ARMOR_IDS = { "def", "block", "thorn", "heal", "xp", "upg" };
	public static final String[] WAND_IDS = { "dmg", "cap", "xp", "upg" };
	public static final String[] RING_IDS = { "pow", "xp", "upg" };
	public static final String[] ARTIFACT_IDS = { "cap", "xp", "upg" };
	public static final String[] CONSUMABLE_IDS = { "save", "xp" };
	public static final String[] FOOD_IDS = { "save", "xp", "meal" };
	public static final String[] BOMB_IDS = { "save", "xp", "boom" };

	private static final HashMap<String, Integer> MAX = new HashMap<>();
	private static final HashMap<String, Long> BASE = new HashMap<>();
	public static final double[] RARITY_COST = { 1, 0.5, 0.25, 0.12, 0.06 };

	static {
		MAX.put( "def", 20 ); BASE.put( "def", 12L );
		MAX.put( "block", 15 ); BASE.put( "block", 14L );
		MAX.put( "thorn", 10 ); BASE.put( "thorn", 16L );
		MAX.put( "heal", 10 ); BASE.put( "heal", 18L );
		MAX.put( "dmg", 20 ); BASE.put( "dmg", 12L );
		MAX.put( "cap", 10 ); BASE.put( "cap", 20L );
		MAX.put( "pow", 10 ); BASE.put( "pow", 20L );
		MAX.put( "xp", 10 ); BASE.put( "xp", 25L );
		MAX.put( "upg", 0 ); BASE.put( "upg", 40L );
		MAX.put( "save", 10 ); BASE.put( "save", 15L );
		MAX.put( "meal", 10 ); BASE.put( "meal", 18L );
		MAX.put( "boom", 20 ); BASE.put( "boom", 12L );
	}

	private static HashMap<String, HashMap<String, Integer>> levels = new HashMap<>();

	public static void reset() {
		levels = new HashMap<>();
	}

	public static void store( Bundle bundle ) {
		StringBuilder sb = new StringBuilder();
		for (String k : levels.keySet()) {
			for (String id : levels.get( k ).keySet() ) {
				sb.append( k ).append( '|' ).append( id ).append( '|' ).append( levels.get( k ).get( id ) ).append( '\n' );
			}
		}
		bundle.put( "gearenhance", sb.toString() );
	}

	public static void restore( Bundle bundle ) {
		levels = new HashMap<>();
		if (!bundle.contains( "gearenhance" )) return;
		for (String line : bundle.getString( "gearenhance" ).split( "\n" )) {
			String[] p = line.split( "\\|" );
			if (p.length < 3) continue;
			try {
				map( p[0] ).put( p[1], Integer.parseInt( p[2] ) );
			} catch (Exception ignored) {
			}
		}
	}

	private static HashMap<String, Integer> map( String cls ) {
		HashMap<String, Integer> m = levels.get( cls );
		if (m == null) {
			m = new HashMap<>();
			levels.put( cls, m );
		}
		return m;
	}

	public static String[] ids( Class<?> cls ) {
		switch (TypeMastery.category( cls )) {
			case ARMOR: return ARMOR_IDS;
			case WAND: return WAND_IDS;
			case RING: return RING_IDS;
			case ARTIFACT: return ARTIFACT_IDS;
			case CONSUMABLE:
				if (Food.class.isAssignableFrom( cls )) return FOOD_IDS;
				if (Bomb.class.isAssignableFrom( cls )) return BOMB_IDS;
				return CONSUMABLE_IDS;
			default: return new String[0];
		}
	}

	public static String catKey( Class<?> cls ) {
		return TypeMastery.category( cls ).name().toLowerCase();
	}

	public static int level( Class<?> cls, String id ) {
		Integer v = levels.get( cls.getName() ) == null ? null : levels.get( cls.getName() ).get( id );
		return v == null ? 0 : v;
	}

	public static int max( String id ) {
		return MAX.get( id );
	}

	public static boolean maxed( Class<?> cls, String id ) {
		return max( id ) > 0 && level( cls, id ) >= max( id );
	}

	public static BigInteger cost( Class<?> cls, String id ) {
		int n = level( cls, id );
		double growth = id.equals( "upg" ) ? Math.pow( 1.5, n ) : Math.pow( n + 1, 1.5 );
		return BigInteger.valueOf( Math.max( 1, Math.round( BASE.get( id ) * RARITY_COST[TypeMastery.rarity( cls )] * growth ) ) );
	}

	public static final int OK = 0, NO_HERO = 1, MAXED = 2, BROKE = 3, NO_COPY = 4;

	private static Item findCopy( Class<?> cls ) {
		Hero h = Dungeon.hero;
		if (h == null) return null;
		for (Item i : h.belongings.getEquippedArray()) {
			if (i != null && i.getClass() == cls) return i;
		}
		for (Item i : h.belongings.backpack.items) {
			if (i.getClass() == cls) return i;
		}
		return null;
	}

	public static int buy( Class<?> cls, String id ) {
		if (Dungeon.hero == null) return NO_HERO;
		if (maxed( cls, id )) return MAXED;
		String cur = TypeMastery.define( cls );
		BigInteger c = cost( cls, id );
		if (!Currencies.canAfford( cur, c )) return BROKE;
		Item copy = null;
		if (id.equals( "upg" )) {
			copy = findCopy( cls );
			if (copy == null) return NO_COPY;
		}
		Currencies.spend( cur, c );
		map( cls.getName() ).put( id, level( cls, id ) + 1 );
		if (copy != null) copy.upgrade();
		return OK;
	}

	public static boolean consumed( Item item, BigInteger before, Hero hero ) {
		return !hero.belongings.backpack.contains( item ) || item.quantity().compareTo( before ) < 0;
	}

	public static void consumableUsed( Item item, Hero hero ) {
		Class<?> cls = item.getClass();
		if (hero == null || TypeMastery.category( cls ) != TypeMastery.Cat.CONSUMABLE) return;
		TypeMastery.addKill( cls, 1 + killXpBonus( cls ) );
		BattlePass.onConsumableUsed( item );
		int save = level( cls, "save" );
		if (save > 0 && Random.Float() * 100f < 3f * save) {
			Item copy = item.duplicate();
			if (copy == null) return;
			copy.quantity( BigInteger.ONE );
			if (!copy.collect( hero.belongings.backpack )) Dungeon.level.drop( copy, hero.pos ).sprite.drop();
			GLog.p( Messages.get( GearEnhance.class, "saved", item.name() ) );
		}
	}

	public static float foodMult( Item item ) {
		return 1f + 0.05f * level( item.getClass(), "meal" );
	}

	public static BigInteger bombDamage( Item bomb, BigInteger dmg ) {
		int l = level( bomb.getClass(), "boom" );
		return l == 0 ? dmg : dmg.add( pct( dmg, 0.05d * l ) );
	}

	public static long killXpBonus( Class<?> cls ) {
		return level( cls, "xp" );
	}

	private static BigInteger pct( BigInteger v, double f ) {
		return Big.round( Big.dec( v ).multiply( Big.dec( f ) ) );
	}

	public static double armorDrMult( Armor a ) {
		return 1d + 0.05d * level( a.getClass(), "def" );
	}

	public static BigInteger armorProc( Armor a, Char attacker, Char defender, BigInteger damage ) {
		Class<?> c = a.getClass();
		int block = level( c, "block" );
		int thorn = level( c, "thorn" );
		int heal = level( c, "heal" );
		if (block == 0 && thorn == 0 && heal == 0) return damage;
		if (defender != Dungeon.hero || damage.signum() <= 0) return damage;
		if (block > 0) damage = damage.subtract( pct( damage, 0.01d * block ) );
		if (thorn > 0 && attacker != null && attacker != defender && attacker.isAlive()) {
			attacker.damage( pct( damage, 0.03d * thorn ).max( BigInteger.ONE ), a );
		}
		if (heal > 0) defender.HP = defender.HP.add( pct( damage, 0.01d * heal ) ).min( defender.HT );
		return damage;
	}

	public static BigInteger wandDamage( Wand w, BigInteger dmg ) {
		int l = level( w.getClass(), "dmg" );
		return l == 0 ? dmg : dmg.add( pct( dmg, 0.05d * l ) );
	}

	public static BigInteger wandCharges( Wand w, BigInteger max ) {
		int l = level( w.getClass(), "cap" );
		return l == 0 ? max : max.add( BigInteger.valueOf( ( l + 1 ) / 2 ) );
	}

	public static BigInteger ringBonus( Ring r, BigInteger bonus ) {
		int l = level( r.getClass(), "pow" );
		return l == 0 || bonus.signum() <= 0 ? bonus : bonus.add( pct( bonus, 0.04d * l ) );
	}

	public static BigInteger artifactCap( Artifact a, BigInteger cap ) {
		int l = level( a.getClass(), "cap" );
		return l == 0 || cap.signum() <= 0 ? cap : cap.add( pct( cap, 0.05d * l ) ).add( BigInteger.valueOf( l ) );
	}
}
