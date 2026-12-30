package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.CardPack;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;
import java.util.Random;

public class CardDrops {

	private static final Random RND = new Random();

	public static void onKill( Mob mob, Object cause ) {
		if ( Dungeon.hero == null || mob.alignment != Char.Alignment.ENEMY ) return;
		String id = Cards.forMob( mob );
		boolean boss = mob.properties().contains( Char.Property.BOSS );
		if ( id != null && ( boss || RND.nextFloat() < 0.06f ) ) {
			Card c = Cards.get( id );
			CardCollection.INSTANCE.add( id );
			GLog.p( Messages.get( WndDuel.class, "got_card", c.name() ) );
		}
		if ( boss || RND.nextFloat() < 0.02f ) {
			Dungeon.level.drop( new CardPack(), mob.pos ).sprite.drop();
		}
	}
}
