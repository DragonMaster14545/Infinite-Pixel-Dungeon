package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.math.BigInteger;
import java.util.ArrayList;

public class BagUpgradeKit extends Item {

	public static final String AC_EXPAND = "EXPAND";

	{
		image = ItemSpriteSheet.BACKPACK;
		stackable = true;
		defaultAction = AC_EXPAND;
		unique = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_EXPAND );
		return actions;
	}

	@Override
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_EXPAND )) {
			final ArrayList<Bag> bags = BagQol.allBags();
			String[] names = new String[bags.size()];
			for (int i = 0; i < names.length; i++) {
				Bag b = bags.get( i );
				names[i] = Messages.titleCase( b.name() ) + " (+" + BagQol.step( b ) + ")";
			}
			GameScene.show( new WndOptions( new ItemSprite( this ), Messages.titleCase( name() ),
					Messages.get( this, "choose" ), names ) {
				@Override
				protected void onSelect( int index ) {
					if (index < 0 || index >= bags.size()) return;
					Bag b = bags.get( index );
					BagQol.upgrade( b );
					detach( hero.belongings.backpack );
					hero.spendAndNext( 1f );
					GLog.p( Messages.get( BagUpgradeKit.class, "done", Messages.titleCase( b.name() ), BagQol.step( b ), BagQol.cap( b ) ) );
				}
			} );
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
		return BigInteger.valueOf( 150 ).multiply( quantity );
	}
}
