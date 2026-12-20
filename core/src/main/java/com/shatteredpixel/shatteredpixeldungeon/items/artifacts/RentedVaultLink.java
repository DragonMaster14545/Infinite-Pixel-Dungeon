package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.currency.CurrencyShop;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVaultLink;
import com.watabou.utils.Bundle;

import java.math.BigInteger;
import java.util.ArrayList;

public class RentedVaultLink extends VaultLink {

	{
		levelCap = 0;
		cursed = false;
		cursedKnown = true;
		defaultAction = null;
	}

	private int turns = 0;

	private static final String TURNS = "turns";

	public int turns() {
		return turns;
	}

	public void addTurns( int amount ) {
		turns = Math.min( CurrencyShop.LINK_CAP, turns + amount );
	}

	public static RentedVaultLink find( Hero hero ) {
		return hero == null ? null : hero.belongings.getItem( RentedVaultLink.class );
	}

	public static boolean active() {
		return Dungeon.hero != null && Dungeon.hero.buff( Rental.class ) != null;
	}

	public static int turnsLeft() {
		RentedVaultLink l = find( Dungeon.hero );
		return l == null ? 0 : l.turns;
	}

	public static void rent( Hero hero, int amount ) {
		RentedVaultLink l = find( hero );
		if (l == null) {
			l = new RentedVaultLink();
			l.addTurns( amount );
			l.identify();
			if (!l.doPickUp( hero )) {
				Dungeon.level.drop( l, hero.pos ).sprite.drop();
			}
		} else {
			l.addTurns( amount );
		}
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( !isEquipped(Dungeon.hero) ? AC_EQUIP : AC_UNEQUIP);
		actions.add( AC_DROP );
		actions.add( AC_THROW );
		if (!cursed) {
			if (isEquipped(Dungeon.hero)) {
				actions.add(0, AC_OPEN);
				actions.add(AC_DEPOSIT_ALL);
				if (Dungeon.practice) actions.add(AC_SWITCH_VAULT);
			}
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public String status() {
		return turns > 0 ? Integer.toString( turns ) : null;
	}

	@Override
	public BigInteger value() {
		return BigInteger.ZERO;
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get( this, "rental", turns,
				Math.round( CurrencyShop.LINK_DISCOUNT * 100 ), CurrencyShop.LINK_ITEMS - CurrencyShop.BASE_ITEMS );
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Rental();
	}

	public class Rental extends ArtifactBuff {

		@Override
		public boolean act() {
			turns--;
			if (turns <= 0) {
				turns = 0;
				expire();
			} else {
				spend( TICK );
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.WAND;
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString( turns );
		}

		@Override
		public String name() {
			return Messages.get( RentedVaultLink.class, "name" );
		}

		@Override
		public String desc() {
			return Messages.get( RentedVaultLink.class, "buff_desc", turns );
		}
	}

	private void expire() {
		Hero hero = Dungeon.hero;
		GLog.w( Messages.get( this, "expired" ) );
		if (isEquipped( hero )) doUnequip( hero, false, false );
		detachAll( hero.belongings.backpack );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TURNS, turns );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		turns = bundle.getInt( TURNS );
	}
}
