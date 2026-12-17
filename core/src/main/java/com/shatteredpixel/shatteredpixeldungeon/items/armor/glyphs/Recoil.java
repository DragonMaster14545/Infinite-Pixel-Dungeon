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

public class Recoil extends Armor.Glyph {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xFF6633 );

	public static void release( Char hero, Char target, BigInteger burst ) {
		BigInteger splash = Big.round( Big.dec( burst ).multiply( Big.dec( 0.5 ) ) );
		for (Char ch : Actor.chars()) {
			if ( ch != target && ch != hero && ch.isAlive() && ch.alignment != hero.alignment
					&& Dungeon.level.distance( ch.pos, target.pos ) <= 1 ) {
				ch.damage( splash, hero );
			}
		}
	}

	@Override
	public BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage ) {
		if ( defender instanceof Hero && damage.signum() > 0 ) {
			GlyphTracker t = GlyphTracker.get( defender );
			BigInteger add = Big.round( Big.dec( damage ).multiply( Big.dec( 0.25 * procChanceMultiplier( defender ) ) ) );
			t.recoil = t.recoil.add( add ).min( defender.HT.divide( BigInteger.valueOf( 2 ) ).max( BigInteger.ONE ) );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
