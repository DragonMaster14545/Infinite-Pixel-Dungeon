package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Random;
import java.math.BigInteger;
import java.util.Collections;

public class Tethering extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x99FF66 );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		if ( Random.Float() < 0.5f * procChanceMultiplier( attacker ) ) {
			java.util.ArrayList<Char> near = new java.util.ArrayList<>();
			for (Char ch : Actor.chars()) {
				if ( ch != defender && ch.isAlive() && ch.alignment != attacker.alignment
						&& Dungeon.level.distance( ch.pos, defender.pos ) <= 5 ) {
					near.add( ch );
				}
			}
			Collections.sort( near, (a, b ) -> Dungeon.level.distance( a.pos, defender.pos ) - Dungeon.level.distance( b.pos, defender.pos ) );
			for (int i = 0; i < Math.min( 2, near.size() ); i++) {
				near.get( i ).damage( EnchantBuffs.pct( damage, 0.35 ), this );
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
