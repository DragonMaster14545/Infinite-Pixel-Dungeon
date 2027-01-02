package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.math.BigInteger;
import java.util.ArrayList;

public abstract class BattlepassUnlocker extends Item {

	public static final String AC_USE = "USE";

	{
		defaultAction = AC_USE;
		stackable = true;
	}

	protected abstract boolean blocked();

	protected abstract void unlock();

	protected abstract String blockedKey();

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if ( action.equals( AC_USE ) ) {
			if ( blocked() ) {
				GLog.w( Messages.get( this, blockedKey() ) );
				return;
			}
			detach( hero.belongings.backpack );
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( 1f );
			unlock();
			GLog.p( Messages.get( this, "unlocked" ) );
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
}
