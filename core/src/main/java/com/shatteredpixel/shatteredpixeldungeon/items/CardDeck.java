package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCards;
import java.math.BigInteger;
import java.util.ArrayList;

public class CardDeck extends Item {

	public static final String AC_PLAY = "PLAY";

	{
		image = ItemSpriteSheet.PRISON_PAGE;
		defaultAction = AC_PLAY;
		stackable = false;
		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_PLAY );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if ( action.equals( AC_PLAY ) ) GameScene.show( new WndCards() );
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
		return BigInteger.ZERO;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		private static final int OUT_QUANTITY = 1;

		{
			inputs =  new Class[]{Blueprint.class, ScrollOfUpgrade.class};
			inQuantity = new int[]{1, 1};

			cost = 75;

			output = Notebook.class;
			outQuantity = OUT_QUANTITY;
		}

	}
}
