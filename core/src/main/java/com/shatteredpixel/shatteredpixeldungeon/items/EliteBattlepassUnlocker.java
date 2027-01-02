package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.BattlePass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.math.BigInteger;

public class EliteBattlepassUnlocker extends BattlepassUnlocker {

	{
		image = ItemSpriteSheet.GOLDEN_KEY;
	}

	@Override
	public BigInteger value() {
		return BigInteger.valueOf( 5 );
	}

	@Override
	protected boolean blocked() {
		return !BattlePass.isPremium() || BattlePass.isElite();
	}

	@Override
	protected String blockedKey() {
		return BattlePass.isPremium() ? "already" : "need_premium";
	}

	@Override
	protected void unlock() {
		BattlePass.isElite();
		BattlePass.elite = true;
		BattlePass.saveGlobal();
	}
}
