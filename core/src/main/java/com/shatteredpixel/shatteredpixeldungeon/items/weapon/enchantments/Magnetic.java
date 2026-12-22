package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Magnetic extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x3366FF );

	public static int radius( Char ch ) {
		float bonus = Math.max( 0f, Math.min( 5f, RingOfArcana.enchantPowerMultiplier( ch ) - 1f ) );
		return 3 + Math.min( 9, (int) ( bonus * 10f ) );
	}

	public static int maxItems( Char ch ) {
		float bonus = Math.max( 0f, Math.min( 5f, RingOfArcana.enchantPowerMultiplier( ch ) - 1f ) );
		return 3 + Math.min( 21, (int) ( bonus * 20f ) );
	}

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		if ( attacker instanceof Hero ) {
			final Hero hero = (Hero) attacker;
			int radius = radius( hero );
			int limit = maxItems( hero );
			ArrayList<Heap> heaps = new ArrayList<>();
			for (Heap heap : new ArrayList<>( Dungeon.level.heaps.valueList() )) {
				if ( heap.type == Heap.Type.HEAP && Dungeon.level.distance( heap.pos, hero.pos ) <= radius ) heaps.add( heap );
			}
			Collections.sort( heaps, new Comparator<Heap>() {
				@Override
				public int compare( Heap a, Heap b ) {
					return Dungeon.level.distance( a.pos, hero.pos ) - Dungeon.level.distance( b.pos, hero.pos );
				}
			} );
			int pulled = 0;
			for (Heap heap : heaps) {
				if ( pulled >= limit ) break;
				if ( Random.Float() < 0.7f ) {
					Item item = heap.pickUp();
					if ( item != null && !item.doPickUp( hero, hero.pos ) ) {
						Dungeon.level.drop( item, hero.pos );
					}
					pulled++;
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
