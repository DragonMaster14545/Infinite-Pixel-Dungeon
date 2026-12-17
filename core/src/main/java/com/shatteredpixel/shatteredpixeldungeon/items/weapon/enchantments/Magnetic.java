package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.math.BigInteger;

public class Magnetic extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x3366FF );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		if ( attacker instanceof Hero ) {
			Hero hero = (Hero) attacker;
			for (Heap heap : new java.util.ArrayList<>( Dungeon.level.heaps.valueList() )) {
				if ( heap.type == Heap.Type.HEAP
						&& Dungeon.level.distance( heap.pos, hero.pos ) <= 3 && Random.Float() < 0.7f ) {
					Item item = heap.pickUp();
					if ( item != null && !item.doPickUp( hero, hero.pos ) ) {
						Dungeon.level.drop( item, hero.pos );
					}
				}
			}
		}
		if ( Dungeon.level.distance( attacker.pos, defender.pos ) > 1 && Random.Float() < 0.5f * procChanceMultiplier( attacker ) ) {
			int best = -1;
			for (int n : PathFinder.NEIGHBOURS8) {
				int p = defender.pos + n;
				if ( p >= 0 && p < Dungeon.level.length() && Dungeon.level.passable[p] && Actor.findChar( p ) == null
						&& Dungeon.level.distance( p, attacker.pos ) < Dungeon.level.distance( defender.pos, attacker.pos )
						&& ( best == -1 || Dungeon.level.distance( p, attacker.pos ) < Dungeon.level.distance( best, attacker.pos ) ) ) {
					best = p;
				}
			}
			if ( best != -1 ) defender.move( best );
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
