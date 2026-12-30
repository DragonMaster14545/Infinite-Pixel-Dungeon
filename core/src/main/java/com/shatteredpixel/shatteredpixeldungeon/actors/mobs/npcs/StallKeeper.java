package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.math.BigInteger;

public class StallKeeper extends Shopkeeper {

	public static final int STALLS = 6;
	public static final int[] TINT = { 0x4F8FFF, 0xB070FF, 0xFF6644, 0x44CC88, 0xE0B040, 0xFF66CC };

	public int stall = 0;

	public StallKeeper() {
		super();
	}

	public StallKeeper stall( int s ) {
		stall = Math.max( 0, Math.min( STALLS - 1, s ) );
		return this;
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		s.tint( TINT[stall], 0.35f );
		return s;
	}

	@Override
	public String name() {
		return Messages.get( StallKeeper.class, "name_" + stall );
	}

	@Override
	public String description() {
		return Messages.get( StallKeeper.class, "desc_" + stall );
	}

	@Override
	public void damage( BigInteger dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean interact( Char c ) {
		if (c != Dungeon.hero) return false;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndMessage( Messages.get( StallKeeper.class, "talk_" + stall ) ) );
			}
		} );
		return true;
	}

	private static final String STALL = "stall";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STALL, stall );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		stall = bundle.getInt( STALL );
	}
}
