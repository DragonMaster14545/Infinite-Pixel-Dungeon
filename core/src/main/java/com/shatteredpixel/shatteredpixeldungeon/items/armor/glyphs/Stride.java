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

public class Stride extends Armor.Glyph {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0xFFCC33 );

	@Override
	public BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage ) {
		if ( defender instanceof Hero && damage.signum() > 0 ) {
			GlyphTracker t = GlyphTracker.get( defender );
			if ( t.steps > 0 && Random.Float() < Math.min( 0.4f, 0.06f * t.steps * procChanceMultiplier( defender ) ) ) {
				t.steps = 0;
				return BigInteger.ZERO;
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
