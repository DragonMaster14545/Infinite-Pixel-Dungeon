package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.cards.DuelRewards;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.math.BigInteger;
import java.util.ArrayList;

public class CardPack extends Item {

	public static final String AC_OPEN = "OPEN";

	{
		image = ItemSpriteSheet.CAVES_PAGE;
		defaultAction = AC_OPEN;
		stackable = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_OPEN );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if ( action.equals( AC_OPEN ) ) {
			detach( hero.belongings.backpack );
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( 1f );
			DuelRewards.openPack( Math.min( 3, Math.max( 0, Dungeon.depth ) / 6 ) );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public BigInteger value() {
		return BigInteger.valueOf( 30L * quantity.longValue() );
	}
}
