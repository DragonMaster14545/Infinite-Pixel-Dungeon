package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.elements.ElementImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.elements.Elements;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.ArrayList;

public class ScrollOfElementalImbue extends Item {

	public static final String AC_READ = "READ";

	{
		image = ItemSpriteSheet.SCROLL_CREUCH;
		defaultAction = AC_READ;
		stackable = true;
		unique = true;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_READ );
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals( AC_READ )) return Messages.get( this, "ac_read" );
		return super.actionName( action, hero );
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
	public void execute( final Hero hero, String action ) {
		super.execute( hero, action );
		if (!action.equals( AC_READ )) return;
		final Item self = this;
		String[] labels = new String[Elements.COUNT + 1];
		for (int i = 0; i < Elements.COUNT; i++) labels[i] = Elements.name( i );
		labels[Elements.COUNT] = Messages.get( this, "cancel" );
		GameScene.show( new WndOptions( new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite( this ),
				Messages.get( this, "name" ), Messages.get( this, "prompt" ), labels ) {
			@Override
			protected void onSelect( int index ) {
				if (index >= Elements.COUNT) return;
				ElementImbue buff = Buff.affect( hero, ElementImbue.class );
				buff.set( index );
				self.detach( hero.belongings.backpack );
				GLog.p( Messages.get( ScrollOfElementalImbue.class, "applied", Elements.name( index ) ) );
				hero.spendAndNext( Actor.TICK );
			}
		} );
	}
}
