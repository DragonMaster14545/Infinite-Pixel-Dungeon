package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

import java.math.BigInteger;

public class Fracturing extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xAAAAAA );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		EnchantBuffs.Fracture fracture = Buff.affect( defender, EnchantBuffs.Fracture.class );
		damage = damage.add( EnchantBuffs.pct( damage, 0.03 * fracture.stacks * procChanceMultiplier( attacker ) ) );
		if ( fracture.stacks < 10 ) {
			fracture.stacks++;
			if ( defender instanceof Mob ) {
				Mob mob = (Mob) defender;
				mob.defenseSkill = EnchantBuffs.pct( mob.defenseSkill, 0.94 );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
