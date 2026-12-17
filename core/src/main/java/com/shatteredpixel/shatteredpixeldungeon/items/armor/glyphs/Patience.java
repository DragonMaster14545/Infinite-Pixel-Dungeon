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

public class Patience extends Armor.Glyph {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x66AACC );

	public static void reward( Hero hero ) {
		BigInteger cap = Big.round( Big.dec( hero.HT ).multiply( Big.dec( 0.2 ) ) ).max( BigInteger.ONE );
		Barrier barrier = Buff.affect( hero, Barrier.class );
		if ( barrier.shielding().compareTo( cap ) < 0 ) {
			BigInteger gain = Big.round( Big.dec( hero.HT ).multiply( Big.dec( 0.03 ) ) ).max( BigInteger.ONE );
			barrier.incShield( gain );
		}
	}

	@Override
	public BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage ) {
		if ( defender instanceof Hero ) {
			GlyphTracker.get( defender ).idle = 0;
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
