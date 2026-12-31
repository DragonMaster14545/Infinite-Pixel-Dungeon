package com.shatteredpixel.shatteredpixeldungeon.actors.elements;

import com.shatteredpixel.shatteredpixeldungeon.Achievements;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Frostbite;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blooming;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Collective;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Fracturing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Laserised;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Racked;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Scorching;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.math.BigInteger;

public final class Elements {

	private Elements() {}

	public static final int FIRE = 0;
	public static final int POISON = 1;
	public static final int BLEED = 2;
	public static final int SHOCK = 3;
	public static final int FROST = 4;
	public static final int ACID = 5;
	public static final int HOLY = 6;
	public static final int SHADOW = 7;
	public static final int COUNT = 8;

	public static final int[] COLOR = { 0xFF6622, 0x66CC33, 0xCC2222, 0xFFEE33, 0x66CCFF, 0x99AA22, 0xFFFFAA, 0x8844CC };

	public static final int BURST = 0;
	public static final int SPREAD = 1;
	public static final int SHATTER = 2;
	public static final int EXPOSE = 3;
	public static final int SAP = 4;
	public static final int SLOW = 5;
	public static final int DRAIN = 6;
	public static final int PURGE = 7;
	public static final int REACTION_TYPES = 8;

	private static final int[][] REACTION = new int[COUNT][COUNT];

	static {
		set( FIRE, POISON, SPREAD );
		set( FIRE, BLEED, BURST );
		set( FIRE, SHOCK, BURST );
		set( FIRE, FROST, BURST );
		set( FIRE, ACID, EXPOSE );
		set( FIRE, HOLY, BURST );
		set( FIRE, SHADOW, SAP );
		set( POISON, BLEED, SAP );
		set( POISON, SHOCK, SLOW );
		set( POISON, FROST, SLOW );
		set( POISON, ACID, EXPOSE );
		set( POISON, HOLY, PURGE );
		set( POISON, SHADOW, DRAIN );
		set( BLEED, SHOCK, BURST );
		set( BLEED, FROST, SLOW );
		set( BLEED, ACID, EXPOSE );
		set( BLEED, HOLY, PURGE );
		set( BLEED, SHADOW, DRAIN );
		set( SHOCK, FROST, SHATTER );
		set( SHOCK, ACID, SPREAD );
		set( SHOCK, HOLY, BURST );
		set( SHOCK, SHADOW, SLOW );
		set( FROST, ACID, SHATTER );
		set( FROST, HOLY, PURGE );
		set( FROST, SHADOW, SAP );
		set( ACID, HOLY, EXPOSE );
		set( ACID, SHADOW, SAP );
		set( HOLY, SHADOW, BURST );
	}

	private static void set( int a, int b, int type ) {
		REACTION[a][b] = type;
		REACTION[b][a] = type;
	}

	public static int reaction( int a, int b ) {
		return REACTION[a][b];
	}

	public static String name( int element ) {
		return Messages.get( Elements.class, "name_" + element );
	}

	public static final float MARK_TURNS = 8f;
	public static final int POWER_CAP = 400;
	public static final int WARD_CAP = 90;

	public static boolean hasMark( Char target, int element ) {
		ElementMark m = target.buff( ElementMark.class );
		if (m != null && m.has( element )) return true;
		switch (element) {
			case FIRE: return target.buff( Burning.class ) != null;
			case POISON: return target.buff( Poison.class ) != null;
			case BLEED: return target.buff( Bleeding.class ) != null;
			case FROST: return target.buff( Chill.class ) != null || target.buff( Frost.class ) != null;
			case ACID: return target.buff( Corrosion.class ) != null;
			default: return false;
		}
	}

	private static void clearMark( Char target, int element ) {
		ElementMark m = target.buff( ElementMark.class );
		if (m != null) m.clear( element );
		switch (element) {
			case FIRE: Buff.detach( target, Burning.class ); break;
			case POISON: Buff.detach( target, Poison.class ); break;
			case BLEED: Buff.detach( target, Bleeding.class ); break;
			case FROST: Buff.detach( target, Chill.class ); break;
			case ACID: Buff.detach( target, Corrosion.class ); break;
			default: break;
		}
	}

	public static int heroPower( Hero h, int e ) {
		int p = 0;
		if (h.belongings.weapon() instanceof Weapon) {
			Weapon w = (Weapon) h.belongings.weapon();
			if (w.enchantment != null) p += enchantElement( w.enchantment ) == e ? 25 : 0;
		}
		ElementImbue imbue = h.buff( ElementImbue.class );
		if (imbue != null && imbue.element == e) p += 30;
		if (h.heroClass == HeroClass.MAGE && (e == FIRE || e == FROST || e == SHOCK)) p += 10;
		if (h.heroClass == HeroClass.ROGUE && (e == POISON || e == BLEED)) p += 10;
		if (h.heroClass == HeroClass.HUNTRESS && (e == POISON || e == SHOCK)) p += 10;
		if (h.heroClass == HeroClass.WARRIOR && (e == FIRE || e == BLEED)) p += 10;
		if (h.heroClass == HeroClass.DUELIST && (e == FROST || e == SHADOW)) p += 10;
		if (h.heroClass == HeroClass.RAT_KING && (e == POISON || e == ACID)) p += 10;
		return Math.min( POWER_CAP, p );
	}

	public static boolean hasSource( Hero h, int e ) {
		if (h.belongings.weapon() instanceof Weapon) {
			Weapon w = (Weapon) h.belongings.weapon();
			if (w.enchantment != null && enchantElement( w.enchantment ) == e) return true;
		}
		ElementImbue imbue = h.buff( ElementImbue.class );
		return imbue != null && imbue.element == e;
	}

	public static int enchantElement( Weapon.Enchantment en ) {
		if (en instanceof Blazing || en instanceof Scorching) return FIRE;
		if (en instanceof Blooming) return POISON;
		if (en instanceof Vampiric || en instanceof Racked) return BLEED;
		if (en instanceof Shocking || en instanceof Laserised) return SHOCK;
		if (en instanceof Chilling) return FROST;
		if (en instanceof Fracturing) return ACID;
		if (en instanceof Collective) return HOLY;
		if (en instanceof Corrupting || en instanceof Grim) return SHADOW;
		return -1;
	}

	public static int heroWard( Hero h, int e ) {
		int w = 0;
		Armor a = h.belongings.armor();
		if (a != null && a.glyph != null) {
			if (a.glyph instanceof Brimstone && e == FIRE) w += 25;
			if (a.glyph instanceof Frostbite && e == FROST) w += 25;
			if (a.glyph instanceof Potential && e == SHOCK) w += 25;
			if (a.glyph instanceof AntiMagic && (e == HOLY || e == SHADOW || e == ACID)) w += 20;
		}
		BigInteger ring = Ring.getBuffedBonus( h, RingOfElements.Resistance.class );
		if (ring.signum() > 0 && e != HOLY && e != SHADOW && e != BLEED) {
			w += Math.min( 60, Big.toInt( ring.min( BigInteger.valueOf( 20 ) ) ) * 3 );
		}
		return Math.min( WARD_CAP, w );
	}

	public static BigInteger afterWard( Char target, BigInteger dmg, int element ) {
		if (!(target instanceof Hero)) return dmg;
		int ward = heroWard( (Hero) target, element );
		if (ward <= 0) return dmg;
		return Big.trunc( Big.dec( dmg ).multiply( Big.dec( 100 - ward ) ).divide( Big.dec( 100 ) ) );
	}

	public static void apply( Char attacker, Char target, int element, BigInteger baseHit, int power ) {
		apply( attacker, target, element, baseHit, power, true );
	}

	public static void apply( Char attacker, Char target, int element, BigInteger baseHit, int power, boolean react ) {
		if (target == null || !target.isAlive() || power <= 0 || baseHit.signum() <= 0) return;
		int p = Math.min( POWER_CAP, power );
		BigInteger dmg = Big.trunc( Big.dec( baseHit ).multiply( Big.dec( p ) ).divide( Big.dec( 100 ) ) ).max( BigInteger.ONE );
		if (element == HOLY && (Char.hasProp( target, Char.Property.UNDEAD ) || Char.hasProp( target, Char.Property.DEMONIC ))) {
			dmg = Big.trunc( Big.dec( dmg ).multiply( Big.dec( 1.5 ) ) );
		}

		int reacted = -1;
		if (react) {
			for (int other = 0; other < COUNT; other++) {
				if (other != element && hasMark( target, other )) {
					reacted = other;
					break;
				}
			}
		}

		ElementMark mark = Buff.affect( target, ElementMark.class );
		mark.mark( element, MARK_TURNS );

		if (reacted >= 0) {
			int type = reaction( element, reacted );
			reactionEffect( attacker, target, element, reacted, type, dmg, p );
		}
		if (!target.isAlive()) return;

		nativeEffect( attacker, target, element, dmg, p );

		if (target.isAlive()) {
			target.damage( dmg, new ElementSource( element ) );
		}
		if (target.sprite != null && target.isAlive()) {
			target.sprite.showStatus( CharSprite.WARNING, name( element ) );
		}
	}

	private static void heal( Char who, BigInteger amount ) {
		if (who == null || !who.isAlive() || amount.signum() <= 0) return;
		who.HP = who.HP.add( amount ).min( who.HT );
		if (who.sprite != null) who.sprite.showStatus( CharSprite.POSITIVE, amount.toString() );
	}

	private static void nativeEffect( Char attacker, Char target, int element, BigInteger dmg, int power ) {
		switch (element) {
			case FIRE:
				Buff.affect( target, Burning.class ).reignite( target );
				break;
			case POISON:
				Buff.affect( target, Poison.class ).set( 3 + power / 20 );
				break;
			case BLEED:
				Buff.affect( target, Bleeding.class ).set( 3 + power / 25 );
				break;
			case SHOCK:
				arc( attacker, target, dmg );
				Buff.prolong( target, Cripple.class, 2f );
				break;
			case FROST:
				Buff.prolong( target, Chill.class, 3f );
				break;
			case ACID:
				Buff.affect( target, Corrosion.class ).set( 4f, BigInteger.ONE.max( dmg.divide( BigInteger.TEN ) ) );
				break;
			case HOLY:
				if (attacker != null && attacker.alignment != Char.Alignment.ENEMY) heal( attacker, dmg.divide( BigInteger.TEN ) );
				break;
			case SHADOW:
				heal( attacker, dmg.divide( BigInteger.TEN ) );
				Buff.prolong( target, Hex.class, 3f );
				break;
			default:
				break;
		}
	}

	private static void arc( Char attacker, Char target, BigInteger dmg ) {
		BigInteger half = dmg.shiftRight( 1 ).max( BigInteger.ONE );
		for (int i : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar( target.pos + i );
			if (ch == null || ch == target || ch == attacker || !ch.isAlive()) continue;
			if (attacker != null && ch.alignment == attacker.alignment) continue;
			ch.damage( half, new ElementSource( SHOCK ) );
		}
	}

	private static void reactionEffect( Char attacker, Char target, int a, int b, int type, BigInteger dmg, int power ) {
		if (attacker instanceof Hero) Achievements.onReaction();
		switch (type) {
			case BURST:
				target.damage( dmg, new ElementSource( a ) );
				break;
			case SHATTER:
				target.damage( Big.trunc( Big.dec( dmg ).multiply( Big.dec( 1.5 ) ) ), new ElementSource( a ) );
				break;
			case SPREAD:
				for (int i : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar( target.pos + i );
					if (ch == null || ch == target || ch == attacker || !ch.isAlive()) continue;
					if (attacker != null && ch.alignment == attacker.alignment) continue;
					apply( attacker, ch, a, dmg, 50, false );
				}
				break;
			case EXPOSE:
				Buff.prolong( target, Vulnerable.class, 5f );
				break;
			case SAP:
				Buff.prolong( target, Weakness.class, 5f );
				break;
			case SLOW:
				Buff.prolong( target, Slow.class, 5f );
				break;
			case DRAIN:
				heal( attacker, dmg.shiftRight( 2 ) );
				break;
			case PURGE:
				clearMark( target, b );
				target.damage( dmg.shiftRight( 1 ).max( BigInteger.ONE ), new ElementSource( a ) );
				break;
			default:
				break;
		}
		if (target.sprite != null && target.isAlive()) {
			target.sprite.showStatus( CharSprite.WARNING, Messages.get( Elements.class, "reaction_" + type ) );
		}
	}

	public static boolean chance( int percent ) {
		return Random.Float() * 100f < percent;
	}
}
