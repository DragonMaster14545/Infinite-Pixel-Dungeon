package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;
import java.math.BigInteger;

public class Rewinding extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xFFDD33 );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		if ( attacker instanceof Hero && Random.Float() < 0.2f * procChanceMultiplier( attacker ) ) {
			EnchantBuffs.rewind( (Hero) attacker );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
