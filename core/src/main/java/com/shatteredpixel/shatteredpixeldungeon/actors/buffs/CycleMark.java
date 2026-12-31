package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle.Affix;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle.CycleScale;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle.HeroPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle.MobWeapon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle.WeaponIcon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;

public class CycleMark extends ChampionEnemy {

	{
		color = 0xAA55FF;
	}

	public boolean ready = false;
	public boolean minion = false;
	public int[] affixes = new int[0];
	public int immPhys = 0;
	public int immElem = 0;
	public int immMag = 0;
	public double dmgScale = 1.0;
	public float accScale = 1f;
	public double growth = 1.0;
	public int steps = 0;
	public MeleeWeapon weapon = null;
	public float disarmedUntil = 0f;
	public boolean mirrorUsed = false;
	public boolean teleported = false;
	public int summonTimer = 0;

	private WeaponIcon icon = null;

	public boolean has( int affix ) {
		for (int a : affixes) if (a == affix) return true;
		return false;
	}

	public boolean disarmed() {
		return Actor.now() < disarmedUntil;
	}

	public boolean armed() {
		return weapon != null && !disarmed();
	}

	public void disarm( float turns ) {
		disarmedUntil = Actor.now() + turns;
		if (icon != null) icon.setMuted( true );
	}

	private static BigDecimal averageDamage( Mob m ) {
		BigInteger sum = BigInteger.ZERO;
		Random.pushGenerator( HeroPower.SEED + 7 );
		try {
			for (int i = 0; i < HeroPower.SAMPLES; i++) sum = sum.add( m.damageRoll().max( BigInteger.ZERO ) );
		} catch (RuntimeException e) {
			return BigDecimal.ZERO;
		} finally {
			Random.popGenerator();
		}
		return new BigDecimal( sum ).divide( BigDecimal.valueOf( HeroPower.SAMPLES ), CycleScale.MC );
	}

	public void setup( Mob m ) {
		ready = true;
		int cycle = Dungeon.cycle;
		boolean boss = Char.hasProp( m, Char.Property.BOSS );

		HeroPower.Snapshot s = HeroPower.get();
		if (s != null && Dungeon.hero != null) {
			BigDecimal fh = CycleScale.hpFactor( s.hit, new BigDecimal( m.HT ) );
			if (fh.compareTo( BigDecimal.ONE ) > 0) {
				BigDecimal ratio = new BigDecimal( m.HP.max( BigInteger.ONE ) );
				m.HT = Big.round( new BigDecimal( m.HT ).multiply( fh, CycleScale.MC ) ).max( BigInteger.ONE );
				m.HP = Big.round( ratio.multiply( fh, CycleScale.MC ) ).max( BigInteger.ONE ).min( m.HT );
			}
			BigDecimal md = averageDamage( m );
			dmgScale = CycleScale.clampDamage( CycleScale.damageFactor( s.ht, s.dr, md ) );
			BigInteger def = Dungeon.hero.defenseSkill( m );
			BigInteger atk = m.attackSkill( Dungeon.hero );
			accScale = (float) CycleScale.accuracyFactor( new BigDecimal( def.max( BigInteger.ZERO ) ), new BigDecimal( atk.max( BigInteger.ZERO ) ) );
		}

		immPhys = CycleScale.immunity( cycle, Random.Int( CycleScale.IMMUNITY_ROLL_MAX + 1 ) );
		immElem = CycleScale.immunity( cycle, Random.Int( CycleScale.IMMUNITY_ROLL_MAX + 1 ) );
		immMag = CycleScale.immunity( cycle, Random.Int( CycleScale.IMMUNITY_ROLL_MAX + 1 ) );

		if (!minion) {
			boolean withAffixes = CycleScale.rollsAffixes( cycle, boss, Random.Float() );
			ArrayList<Integer> pool = new ArrayList<>();
			for (int i = 0; i < Affix.COUNT; i++) {
				if (boss && (i == Affix.SUMMONER || i == Affix.TELEPORTER)) continue;
				pool.add( i );
			}
			Collections.shuffle( pool, new java.util.Random( Random.Long() ) );
			int n = withAffixes ? Math.min( pool.size(), CycleScale.affixCount( cycle ) ) : 0;
			affixes = new int[n];
			for (int i = 0; i < n; i++) affixes[i] = pool.get( i );
			if (n > 0) color = Affix.COLOR[affixes[0]];

			if (Random.Float() < CycleScale.weaponChance( cycle, boss )) {
				weapon = MobWeapon.create( cycle, Dungeon.depth );
			}
		}
		if (m.sprite != null) {
			fx( false );
			fx( true );
		}
	}

	public double damageFactor() {
		double f = dmgScale * growth;
		if (has( Affix.BRUTAL )) f *= 1.5;
		if (armed()) f *= 1.0 + MobWeapon.share( weapon );
		return Math.min( CycleScale.MAX_DAMAGE_FACTOR, f );
	}

	public float accuracy() {
		double f = accScale * Math.sqrt( growth );
		if (has( Affix.KEEN )) f *= 1.4;
		if (armed()) f *= weapon.accuracyFactor( target, Dungeon.hero );
		return (float) Math.min( 1e30, f );
	}

	public float evasion() {
		double f = Math.sqrt( growth );
		if (has( Affix.KEEN )) f *= 1.4;
		return (float) Math.min( 1e30, f );
	}

	public float attackDelayFactor() {
		float f = 1f / (float) Math.sqrt( CycleScale.growthSpeed( steps ) );
		if (has( Affix.HASTY )) f *= 0.8f;
		if (armed()) f *= weapon.delayFactor( target );
		return f;
	}

	@Override
	public float speedFactor() {
		float f = (float) CycleScale.growthSpeed( steps );
		if (has( Affix.HASTY )) f *= 1.5f;
		return f;
	}

	@Override
	public boolean canAttackWithExtraReach( Char enemy ) {
		if (!armed()) return false;
		int reach = weapon.reachFactor( target );
		if (reach <= 1) return false;
		if (Dungeon.level.distance( target.pos, enemy.pos ) > reach) return false;
		return new Ballistica( target.pos, enemy.pos, Ballistica.PROJECTILE ).collisionPos == enemy.pos;
	}

	@Override
	public BigInteger onAttackDamage( Char enemy, BigInteger damage ) {
		if (armed()) {
			try {
				damage = weapon.proc( target, enemy, damage );
			} catch (RuntimeException e) {
				weapon.enchantment = null;
			}
		}
		return damage;
	}

	private BigInteger percent( BigInteger v, int pct ) {
		return Big.trunc( Big.dec( v ).multiply( Big.dec( pct ) ).divide( Big.dec( 100 ) ) ).max( BigInteger.ONE );
	}

	@Override
	public boolean act() {
		if (!(target instanceof Mob) || !target.isAlive()) {
			spend( CycleScale.GROWTH_TURNS * TICK );
			return true;
		}
		Mob m = (Mob) target;
		steps++;
		growth *= CycleScale.GROWTH_STEP;
		BigInteger addMax = m.HT.divide( BigInteger.valueOf( 100 ) ).max( BigInteger.ONE );
		BigInteger addCur = m.HP.divide( BigInteger.valueOf( 100 ) ).max( BigInteger.ONE );
		m.HT = m.HT.add( addMax );
		m.HP = m.HP.add( addCur ).min( m.HT );

		if (has( Affix.REGENERATING )) m.HP = m.HP.add( percent( m.HT, 3 ) ).min( m.HT );
		if (has( Affix.BARRIERED ) && m.buff( Barrier.class ) == null) {
			Buff.affect( m, Barrier.class ).setShield( percent( m.HT, 25 ) );
		}
		if (has( Affix.SUMMONER )) {
			summonTimer++;
			if (summonTimer >= 10) {
				summonTimer = 0;
				summon( m );
			}
		}
		spend( CycleScale.GROWTH_TURNS * TICK );
		return true;
	}

	private void summon( Mob m ) {
		if (m.state == m.SLEEPING || m.alignment != Char.Alignment.ENEMY) return;
		int count = 0;
		for (Mob other : Dungeon.level.mobs) {
			CycleMark cm = other.buff( CycleMark.class );
			if (cm != null && cm.minion && other.isAlive()) count++;
		}
		if (count >= 4) return;
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			int c = m.pos + i;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar( c ) == null) cells.add( c );
		}
		if (cells.isEmpty()) return;
		Mob clone = Reflection.newInstance( m.getClass() );
		if (clone == null) return;
		CycleMark cm = Buff.affect( clone, CycleMark.class );
		cm.minion = true;
		clone.pos = Random.element( cells );
		clone.EXP = BigInteger.ZERO;
		clone.state = clone.HUNTING;
		GameScene.add( clone );
		if (clone.sprite != null) clone.sprite.alpha( 0f );
	}

	@Override
	public void fx( boolean on ) {
		super.fx( on );
		if (on) {
			if (weapon != null && icon == null && target instanceof Mob && target.sprite != null) {
				icon = new WeaponIcon( (Mob) target, weapon );
				icon.setMuted( disarmed() );
				GameScene.effect( icon );
			}
		} else if (icon != null) {
			icon.killAndErase();
			icon = null;
		}
	}

	public void dropIcon() {
		if (icon != null) {
			icon.killAndErase();
			icon = null;
		}
	}

	@Override
	public String name() {
		return Messages.get( this, "name", Dungeon.cycle );
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder();
		for (int a : affixes) {
			if (sb.length() > 0) sb.append( "\n" );
			sb.append( "_" ).append( Affix.name( a ) ).append( "_: " ).append( Affix.desc( a ) );
		}
		if (weapon != null) {
			if (sb.length() > 0) sb.append( "\n\n" );
			sb.append( Messages.get( this, disarmed() ? "weapon_disarmed" : "weapon", weapon.name() ) );
		}
		if (minion) {
			if (sb.length() > 0) sb.append( "\n\n" );
			sb.append( Messages.get( this, "minion" ) );
		}
		return sb.toString();
	}

	private static final String READY = "ready";
	private static final String MINION = "minion";
	private static final String AFFIXES = "affixes";
	private static final String IMM_P = "imm_p";
	private static final String IMM_E = "imm_e";
	private static final String IMM_M = "imm_m";
	private static final String DMG = "dmg_scale";
	private static final String ACC = "acc_scale";
	private static final String GROWTH = "growth";
	private static final String STEPS = "steps";
	private static final String WEAPON = "weapon";
	private static final String DISARM = "disarm";
	private static final String MIRROR = "mirror";
	private static final String TELE = "tele";
	private static final String SUMMON = "summon";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( READY, ready );
		bundle.put( MINION, minion );
		bundle.put( AFFIXES, affixes );
		bundle.put( IMM_P, immPhys );
		bundle.put( IMM_E, immElem );
		bundle.put( IMM_M, immMag );
		bundle.put( DMG, Double.toString( dmgScale ) );
		bundle.put( ACC, accScale );
		bundle.put( GROWTH, Double.toString( growth ) );
		bundle.put( STEPS, steps );
		if (weapon != null) bundle.put( WEAPON, weapon );
		bundle.put( DISARM, disarmedUntil );
		bundle.put( MIRROR, mirrorUsed );
		bundle.put( TELE, teleported );
		bundle.put( SUMMON, summonTimer );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		ready = bundle.getBoolean( READY );
		minion = bundle.getBoolean( MINION );
		affixes = bundle.getIntArray( AFFIXES );
		if (affixes == null) affixes = new int[0];
		immPhys = bundle.getInt( IMM_P );
		immElem = bundle.getInt( IMM_E );
		immMag = bundle.getInt( IMM_M );
		try {
			dmgScale = Double.parseDouble( bundle.getString( DMG ) );
			growth = Double.parseDouble( bundle.getString( GROWTH ) );
		} catch (RuntimeException e) {
			dmgScale = 1.0;
			growth = 1.0;
		}
		accScale = bundle.getFloat( ACC );
		steps = bundle.getInt( STEPS );
		weapon = bundle.contains( WEAPON ) ? (MeleeWeapon) bundle.get( WEAPON ) : null;
		disarmedUntil = bundle.getFloat( DISARM );
		mirrorUsed = bundle.getBoolean( MIRROR );
		teleported = bundle.getBoolean( TELE );
		summonTimer = bundle.getInt( SUMMON );
		if (affixes.length > 0) color = Affix.COLOR[affixes[0]];
	}
}
