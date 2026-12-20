package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.math.BigInteger;

public class EnchantBuffs {

	public static BigInteger pct( BigInteger value, double factor ) {
		return Big.round( Big.dec( value ).multiply( Big.dec( factor ) ) );
	}

	public static boolean kills( Char defender, BigInteger damage ) {
		return defender.HP.compareTo( damage ) <= 0;
	}

	public static class Streak extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.COMBO;
		}

		@Override
		public String iconTextDisplay() {
			return String.valueOf( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, Messages.decimalFormat( "#.##", 7f * stacks ) );
		}

		public int target = -1;
		public int stacks = 0;
		public float last = 0;

		public int hit( Char defender ) {
			if ( target == defender.id() && Actor.now() - last <= 2.5f ) {
				stacks = Math.min( stacks + 1, 8 );
			} else {
				target = defender.id();
				stacks = 1;
			}
			last = Actor.now();
			return stacks;
		}

		@Override
		public boolean act() {
			if ( Actor.now() - last > 3f ) {
				detach();
			} else {
				spend( 1f );
			}
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "target", target );
			bundle.put( "stacks", stacks );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			target = bundle.getInt( "target" );
			stacks = bundle.getInt( "stacks" );
			last = Actor.now();
		}
	}

	public static class Mark extends FlavourBuff {

		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", dispTurns( visualcooldown() ) );
		}
		{
			type = buffType.NEGATIVE;
		}
	}

	public static class Echo extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", damage.toString(), repeats );
		}

		public BigInteger damage = BigInteger.ZERO;
		public int repeats = 1;

		public void set( BigInteger damage, int repeats ) {
			this.damage = damage;
			this.repeats = repeats;
			spend( 2f );
		}

		@Override
		public boolean act() {
			if ( target.isAlive() ) {
				target.damage( damage, this );
			}
			if ( target.isAlive() && repeats > 0 && Random.Float() < 0.25f ) {
				repeats--;
				damage = pct( damage, 0.7 );
				spend( 2f );
			} else {
				detach();
			}
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			Big.put( bundle, "damage", damage );
			bundle.put( "repeats", repeats );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			damage = Big.getBig( bundle, "damage" );
			repeats = bundle.getInt( "repeats" );
		}
	}

	public static class Souls extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.SACRIFICE;
		}

		@Override
		public String iconTextDisplay() {
			return String.valueOf( count );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", count );
		}

		public int count = 0;

		@Override
		public boolean act() {
			spend( 1f );
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "count", count );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			count = bundle.getInt( "count" );
		}
	}

	public static class Frenzy extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.FURY;
		}

		@Override
		public String iconTextDisplay() {
			return String.valueOf( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, Messages.decimalFormat( "#.##", 12f * stacks ), left );
		}

		public int stacks = 0;
		public int left = 0;

		public void kill() {
			stacks = Math.min( stacks + 1, 5 );
			left = 8;
		}

		public static float mult( Char ch ) {
			Frenzy f = ch.buff( Frenzy.class );
			return f == null ? 1f : 1f + 0.12f * f.stacks;
		}

		@Override
		public boolean act() {
			left--;
			if ( left <= 0 ) {
				detach();
			} else {
				spend( 1f );
			}
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "stacks", stacks );
			bundle.put( "left", left );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( "stacks" );
			left = bundle.getInt( "left" );
		}
	}

	public static class Fracture extends Buff {

		@Override
		public int icon() {
			return BuffIndicator.DEGRADE;
		}

		@Override
		public String iconTextDisplay() {
			return String.valueOf( stacks );
		}

		@Override
		public String desc() {
			return Messages.get( this, "desc", stacks, Messages.decimalFormat( "#.##", 3f * stacks ), Messages.decimalFormat( "#.##", 100f - 100f * (float) Math.pow( 0.94, stacks ) ) );
		}

		public int stacks = 0;

		@Override
		public boolean act() {
			spend( 5f );
			return true;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "stacks", stacks );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			stacks = bundle.getInt( "stacks" );
		}
	}

	public static void rewind( Hero hero ) {
		MeleeWeapon.Charger charger = hero.buff( MeleeWeapon.Charger.class );
		if ( charger != null ) {
			charger.charges++;
		}
		Wand lowest = null;
		for (Item item : hero.belongings.backpack.items) {
			if ( item instanceof Wand && ( (Wand) item ).curCharges.compareTo( ( (Wand) item ).getMaxCharges() ) < 0 ) {
				if ( lowest == null || ( (Wand) item ).curCharges.compareTo( lowest.curCharges ) < 0 ) lowest = (Wand) item;
			}
		}
		if ( lowest != null ) lowest.gainCharge( 1 );
	}
}
