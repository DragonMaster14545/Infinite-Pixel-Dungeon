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

public class Siphon extends Armor.Glyph {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x33CC66 );

	@Override
	public BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage ) {
		if ( defender instanceof Hero && damage.signum() > 0 ) {
			GlyphTracker t = GlyphTracker.get( defender );
			BigInteger blocked = armor.DRMin().add( armor.DRMax() ).divide( BigInteger.valueOf( 2 ) );
			BigInteger add = Big.round( Big.dec( blocked ).multiply( Big.dec( 0.4 * procChanceMultiplier( defender ) ) ) );
			t.pool = t.pool.add( add ).min( defender.HT.divide( BigInteger.valueOf( 2 ) ).max( BigInteger.ONE ) );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
