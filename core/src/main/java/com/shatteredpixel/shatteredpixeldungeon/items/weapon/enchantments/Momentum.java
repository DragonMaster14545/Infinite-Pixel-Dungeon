package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

import java.math.BigInteger;

public class Momentum extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xFF8800 );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		EnchantBuffs.Streak streak = Buff.affect( attacker, EnchantBuffs.Streak.class );
		int stacks = streak.hit( defender );
		double bonus = 0.07 * stacks * procChanceMultiplier( attacker );
		damage = damage.add( EnchantBuffs.pct( damage, bonus ) );
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
