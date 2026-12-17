package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.math.BigInteger;

public class Hexproof extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x22CC99 );

	@SuppressWarnings("unchecked")
	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		if ( Random.Float() < 0.3f * procChanceMultiplier( attacker ) ) {
			for (Buff b : defender.buffs()) {
				if ( b.type == Buff.buffType.POSITIVE && !( b instanceof ChampionEnemy) ) {
					Class<? extends Buff> bc = b.getClass();
					boolean flavour = b instanceof FlavourBuff;
					b.detach();
					if ( flavour ) {
						Buff.affect( attacker, (Class<? extends FlavourBuff>) bc, 6f );
					}
					break;
				}
			}
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
