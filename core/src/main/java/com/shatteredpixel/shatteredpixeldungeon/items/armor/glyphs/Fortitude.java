package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Random;
import java.math.BigInteger;

public class Fortitude extends Armor.Glyph {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xCCAA44 );

	@Override
	public BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage ) {
		if ( defender.HP.multiply( BigInteger.valueOf( 2 ) ).compareTo( defender.HT ) < 0 ) {
			double cut = Math.min( 0.6, ( 0.2 + 0.02 * Big.toInt( BigInteger.ZERO.max( armor.buffedLvl() ) ) ) * procChanceMultiplier( defender ) );
			damage = damage.subtract( Big.round( Big.dec( damage ).multiply( Big.dec( cut ) ) ) );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
