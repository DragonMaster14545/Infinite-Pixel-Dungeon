package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import com.shatteredpixel.shatteredpixeldungeon.Achievements;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CycleMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.elements.ElementImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.elements.ElementSource;
import com.shatteredpixel.shatteredpixeldungeon.actors.elements.Elements;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfElementalImbue;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.math.BigInteger;

public final class CycleHooks {

	private CycleHooks() {}

	public static final int PHYSICAL = 0;
	public static final int ELEMENTAL = 1;
	public static final int MAGICAL = 2;

	public static final float IMBUE_DROP = 0.01f;
	public static final int STATUS_CHANCE_BASE = 25;
	public static final int STATUS_CHANCE_CAP = 60;
	public static final int STATUS_POWER_BASE = 20;
	public static final int STATUS_POWER_PER_CYCLE = 2;
	public static final int STATUS_POWER_CAP = 150;
	public static final int HERO_PROC_BASE = 15;
	public static final int HERO_PROC_CAP = 60;

	private static boolean reflecting = false;

	public static void ensure( Mob m ) {
		if (Dungeon.cycle < CycleScale.MIN_CYCLE) return;
		if (m.alignment != Char.Alignment.ENEMY || !m.isAlive() || m instanceof NPC) return;
		CycleMark mark = m.buff( CycleMark.class );
		if (mark != null && mark.ready) return;
		if (mark == null) mark = Buff.affect( m, CycleMark.class );
		if (mark == null) return;
		mark.setup( m );
	}

	private static CycleMark mark( Char c ) {
		return c == null ? null : c.buff( CycleMark.class );
	}

	public static double attackFactor( Char attacker, Char enemy ) {
		double f = Crit.roll( attacker );
		CycleMark m = mark( attacker );
		if (m != null && m.ready) f *= m.damageFactor();
		return f;
	}

	public static float accuracy( Char attacker ) {
		CycleMark m = mark( attacker );
		return m != null && m.ready ? m.accuracy() : 1f;
	}

	public static float evasion( Char defender ) {
		CycleMark m = mark( defender );
		return m != null && m.ready ? m.evasion() : 1f;
	}

	public static float attackDelayFactor( Mob mob ) {
		CycleMark m = mark( mob );
		return m != null && m.ready ? m.attackDelayFactor() : 1f;
	}

	private static int elementOf( Object src ) {
		if (src instanceof ElementSource) return ((ElementSource) src).element;
		Class<?> c = src instanceof Class ? (Class<?>) src : src == null ? null : src.getClass();
		if (c == null) return -1;
		if (Burning.class.isAssignableFrom( c )) return Elements.FIRE;
		if (Poison.class.isAssignableFrom( c )) return Elements.POISON;
		if (Bleeding.class.isAssignableFrom( c )) return Elements.BLEED;
		if (Chill.class.isAssignableFrom( c ) || Frost.class.isAssignableFrom( c )) return Elements.FROST;
		if (Corrosion.class.isAssignableFrom( c ) || Ooze.class.isAssignableFrom( c )) return Elements.ACID;
		return -1;
	}

	public static int typeOf( Object src ) {
		if (elementOf( src ) >= 0) return ELEMENTAL;
		Class<?> c = src instanceof Class ? (Class<?>) src : src == null ? null : src.getClass();
		if (c == null) return PHYSICAL;
		if (Char.class.isAssignableFrom( c )) return PHYSICAL;
		if (Wand.class.isAssignableFrom( c ) || Scroll.class.isAssignableFrom( c )
				|| Spell.class.isAssignableFrom( c )) return MAGICAL;
		if (Blob.class.isAssignableFrom( c ) || Trap.class.isAssignableFrom( c )
				|| Bomb.class.isAssignableFrom( c )) return ELEMENTAL;
		return PHYSICAL;
	}

	private static BigInteger pct( BigInteger v, int keep ) {
		return Big.trunc( Big.dec( v ).multiply( Big.dec( keep ) ).divide( Big.dec( 100 ) ) );
	}

	public static BigInteger incoming( Char target, BigInteger dmg, Object src ) {
		if (dmg.signum() <= 0) return dmg;
		CycleMark m = mark( target );
		if (m == null || !m.ready) {
			if (target instanceof Hero) {
				int e = elementOf( src );
				if (e >= 0) return Elements.afterWard( target, dmg, e );
			}
			return dmg;
		}
		BigInteger orig = dmg;
		int type = typeOf( src );
		int imm = type == PHYSICAL ? m.immPhys : type == ELEMENTAL ? m.immElem : m.immMag;
		if (imm > 0) dmg = pct( dmg, 100 - Math.min(CycleScale.IMMUNITY_CAP, imm) );
		if (m.growth > 1.0) {
			dmg = Big.trunc( Big.dec( dmg ).divide( Big.dec( Math.sqrt( m.growth ) ), Big.MC ) );
		}
		if (m.has( Affix.HARDENED )) dmg = pct( dmg, 75 );
		if (m.armed()) {
			BigInteger def = m.weapon.defenseFactor( target );
			if (def != null && def.signum() > 0) dmg = dmg.subtract( def );
		}
		if (m.has( Affix.MIRRORED ) && !m.mirrorUsed) {
			m.mirrorUsed = true;
			if (target.sprite != null) target.sprite.showStatus( CharSprite.POSITIVE, Messages.get( CycleHooks.class, "mirrored" ) );
			return BigInteger.ZERO;
		}
		dmg = dmg.max( orig.signum() > 0 ? BigInteger.ONE : BigInteger.ZERO );

		if (m.has( Affix.TELEPORTER ) && !m.teleported && target.HP.subtract( dmg ).shiftLeft( 1 ).compareTo( target.HT ) < 0) {
			m.teleported = true;
			ScrollOfTeleportation.teleportChar( target );
		}
		if (m.has( Affix.SHIELDING ) && target.isAlive()) {
			Barrier b = Buff.affect( target, Barrier.class );
			BigInteger add = Big.trunc( Big.dec( target.HT ).divide( Big.dec( 20 ) ) ).max( BigInteger.ONE );
			if (b.shielding().compareTo( add ) < 0) b.setShield( add );
		}
		if (m.has( Affix.THORNY ) && src instanceof Char && src != target && !reflecting) {
			reflecting = true;
			try {
				Char attacker = (Char) src;
				if (attacker.isAlive()) attacker.damage( Big.trunc( Big.dec( dmg ).divide( Big.dec( 10 ) ) ).max( BigInteger.ONE ), new ElementSource( Elements.BLEED ) );
			} finally {
				reflecting = false;
			}
		}
		return dmg;
	}

	public static void afterHit( Char attacker, Char enemy, BigInteger dealt ) {
		if (attacker == null || enemy == null || dealt.signum() <= 0) return;
		boolean crit = Crit.lastWasCrit;
		Crit.lastWasCrit = false;
		if (crit && attacker instanceof Hero) Achievements.onCrit();
		if (crit && enemy.sprite != null && enemy.isAlive()) {
			enemy.sprite.showStatus( CharSprite.WARNING, Messages.get( Crit.class, "crit" ) );
		}
		if (!enemy.isAlive()) return;

		CycleMark victim = mark( enemy );
		if (attacker instanceof Hero && victim != null && victim.armed()) {
			float chance = crit ? MobWeapon.CRIT_DISARM : 0f;
			Object wep = ((Hero) attacker).belongings.attackingWeapon();
			if (wep instanceof Rapier || wep instanceof Whip || wep instanceof Sai) chance += MobWeapon.DUELIST_DISARM;
			if (chance > 0f && Random.Float() < chance) {
				victim.disarm( MobWeapon.DISARM_TURNS );
				Achievements.onDisarm();
				if (enemy.sprite != null) enemy.sprite.showStatus( CharSprite.POSITIVE, Messages.get( CycleHooks.class, "disarmed" ) );
			}
		}

		if (attacker instanceof Hero) {
			Hero h = (Hero) attacker;
			for (int e = 0; e < Elements.COUNT; e++) {
				if (!Elements.hasSource( h, e )) continue;
				int p = Elements.heroPower( h, e );
				if (p <= 0) continue;
				int chance = Math.min( HERO_PROC_CAP, HERO_PROC_BASE + p / 2 );
				if (Elements.chance( chance )) Elements.apply( h, enemy, e, dealt, p );
				if (!enemy.isAlive()) return;
			}
			return;
		}

		CycleMark m = mark( attacker );
		if (m == null || !m.ready) return;
		int cycle = Dungeon.cycle;
		int chance = Math.min( STATUS_CHANCE_CAP, STATUS_CHANCE_BASE + cycle );
		int power = Math.min( STATUS_POWER_CAP, STATUS_POWER_BASE + STATUS_POWER_PER_CYCLE * cycle );
		for (int a : m.affixes) {
			if (!enemy.isAlive()) return;
			if (Affix.isStatus( a )) {
				if (!Elements.chance( chance )) continue;
				int e = Affix.element( a );
				if (e >= 0) {
					Elements.apply( attacker, enemy, e, dealt, power );
				} else if (a == Affix.CRIPPLING) {
					Buff.prolong( enemy, Cripple.class, 3f );
				} else if (a == Affix.WEAKENING) {
					Buff.prolong( enemy, Weakness.class, 4f );
				}
			} else if (a == Affix.VAMPIRIC) {
				attacker.HP = attacker.HP.add( pct( dealt, 30 ) ).min( attacker.HT );
			}
		}
	}

	public static void onDeath( Mob mob, Object cause ) {
		CycleMark m = mark( mob );
		if (m == null || !m.ready) return;
		m.dropIcon();
		if (m.has( Affix.EXPLOSIVE )) {
			BigInteger boom = Big.trunc( Big.dec( mob.damageRoll() ).multiply( Big.dec( m.damageFactor() ) ).multiply( Big.dec( 1.5 ) ) ).max( BigInteger.ONE );
			for (int i : PathFinder.NEIGHBOURS8) {
				Char ch = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( mob.pos + i );
				if (ch != null && ch.isAlive() && ch != mob) ch.damage( boom, new ElementSource( Elements.FIRE ) );
			}
		}
		if (m.weapon != null && Random.Float() < MobWeapon.DROP_CHANCE && !m.minion) {
			MeleeWeapon w = m.weapon;
			MobWeapon.shrinkForDrop( w );
			Dungeon.level.drop( w, mob.pos ).sprite.drop();
			m.weapon = null;
		}
		if (!m.minion && Random.Float() < IMBUE_DROP) {
			Dungeon.level.drop( new ScrollOfElementalImbue(), mob.pos ).sprite.drop();
		}
	}
}
