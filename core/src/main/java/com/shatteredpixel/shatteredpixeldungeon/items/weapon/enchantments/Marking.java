package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;
import java.math.BigInteger;

public class Marking extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xCC0044 );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		EnchantBuffs.Mark mark = defender.buff( EnchantBuffs.Mark.class );
		if ( mark != null ) {
			mark.detach();
			damage = damage.add( EnchantBuffs.pct( damage, 0.9 * procChanceMultiplier( attacker ) ) );
		} else if ( Random.Float() < 0.6f * procChanceMultiplier( attacker ) ) {
			Buff.affect( defender, EnchantBuffs.Mark.class, 15f );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
