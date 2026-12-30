package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.math.BigInteger;

public final class MobWeapon {

	private MobWeapon() {}

	public static final int MAX_UPGRADE = 15;
	public static final float SHARE_BASE = 0.10f;
	public static final float SHARE_PER_TIER = 0.08f;
	public static final float SHARE_PER_LEVEL = 0.03f;
	public static final float ENCHANT_START = 0.25f;
	public static final float ENCHANT_PER_CYCLE = 0.03f;
	public static final float ENCHANT_MAX = 0.75f;
	public static final float DROP_CHANCE = 0.10f;
	public static final int DROP_MAX_LEVEL = 3;
	public static final float CRIT_DISARM = 0.20f;
	public static final float DUELIST_DISARM = 0.10f;
	public static final float DISARM_TURNS = 20f;

	private static final Generator.Category[] TIERS = {
		Generator.Category.WEP_T1, Generator.Category.WEP_T2, Generator.Category.WEP_T3,
		Generator.Category.WEP_T4, Generator.Category.WEP_T5
	};

	public static int tierFor( int depth ) {
		return Math.max( 1, Math.min( 5, 1 + (Math.max( 1, depth ) - 1) / 5 ) );
	}

	public static MeleeWeapon create( int cycle, int depth ) {
		int tier = tierFor( depth );
		if (Random.Int( 4 ) == 0) tier += Random.Int( 2 ) == 0 ? -1 : 1;
		tier = Math.max( 1, Math.min( 5, tier ));
		Class<?>[] classes = TIERS[tier - 1].classes;
		if (classes == null || classes.length == 0) return null;
		Object o = Reflection.newInstance( Random.oneOf( classes ) );
		if (!(o instanceof MeleeWeapon)) return null;
		MeleeWeapon w = (MeleeWeapon) o;
		int lvl = Math.min( MAX_UPGRADE, Math.max( 0, cycle ) + Random.Int( 3 ) );
		w.level( BigInteger.valueOf( lvl ) );
		w.cursed = false;
		float ec = Math.min( ENCHANT_MAX, ENCHANT_START + ENCHANT_PER_CYCLE * cycle );
		if (Random.Float() < ec) {
			try {
				w.enchant( Weapon.Enchantment.random() );
			} catch (RuntimeException e) {
				w.enchantment = null;
			}
		}
		return w;
	}

	public static float share( MeleeWeapon w ) {
		int lvl = Math.min( MAX_UPGRADE, w.level().max( BigInteger.ZERO ).min( BigInteger.valueOf( MAX_UPGRADE ) ).intValue() );
		return (SHARE_BASE + SHARE_PER_TIER * (w.tier - 1)) * (1f + SHARE_PER_LEVEL * lvl);
	}

	public static void shrinkForDrop( MeleeWeapon w ) {
		BigInteger cap = BigInteger.valueOf( DROP_MAX_LEVEL );
		if (w.level().compareTo( cap ) > 0) w.level( cap );
		w.cursed = false;
	}
}
