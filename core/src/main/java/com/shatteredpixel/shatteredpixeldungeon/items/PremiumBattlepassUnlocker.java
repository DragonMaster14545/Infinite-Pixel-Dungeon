package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.BattlePass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.math.BigInteger;

public class PremiumBattlepassUnlocker extends BattlepassUnlocker {

	{
		image = ItemSpriteSheet.CRYSTAL_KEY;
	}

	@Override
	public BigInteger value() {
		return BigInteger.valueOf( 1 );
	}

	@Override
	protected boolean blocked() {
		return BattlePass.isPremium();
	}

	@Override
	protected String blockedKey() {
		return "already";
	}

	@Override
	protected void unlock() {
		BattlePass.isPremium();
		BattlePass.premium = true;
		BattlePass.saveGlobal();
	}
}
