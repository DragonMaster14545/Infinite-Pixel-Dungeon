package com.shatteredpixel.shatteredpixeldungeon.cards;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDuel;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Random;

public class DuelRewards {

	private static final Random RND = new Random();

	public static class Claimed extends Buff {

		public ArrayList<Integer> keys = new ArrayList<>();

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			int[] a = new int[keys.size()];
			for (int i = 0; i < a.length; i++) a[i] = keys.get( i );
			bundle.put( "keys", a );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			keys.clear();
			if ( bundle.contains( "keys" ) ) for (int k : bundle.getIntArray( "keys" )) keys.add( k );
		}
	}

	public static final int PAID_PER_FLOOR = 3;

	public static int paidOnFloor() {
		Hero hero = Dungeon.hero;
		if ( hero == null ) return 0;
		Claimed c = hero.buff( Claimed.class );
		if ( c == null ) return 0;
		int n = 0;
		for (int k : c.keys) if ( k / 100 == Dungeon.depth ) n++;
		return n;
	}

	public static int paidLeft() {
		return Math.max( 0, PAID_PER_FLOOR - paidOnFloor() );
	}

	public static int dustFor( Opponents.Opp opp, int tier, boolean elite, boolean paid ) {
		int base = ( 6 + 4 * tier ) * ( opp.boss ? 3 : elite ? 2 : 1 );
		return paid ? base : Math.max( 1, base / 4 );
	}

	public static void give( Opponents.Opp opp, int tier, boolean elite ) {
		CardCollection cc = CardCollection.INSTANCE;
		cc.win( tier );
		Hero hero = Dungeon.hero;
		boolean paid = false;
		if ( hero != null && hero.isAlive() ) {
			Claimed c = Buff.affect( hero, Claimed.class );
			int onFloor = 0;
			for (int k : c.keys) if ( k / 100 == Dungeon.depth ) onFloor++;
			if ( onFloor < PAID_PER_FLOOR ) {
				c.keys.add( Dungeon.depth * 100 + onFloor );
				paid = true;
				loot( hero, opp, tier, elite );
			} else {
				GLog.i( Messages.get( WndDuel.class, "capped", PAID_PER_FLOOR ) );
			}
		}
		int dust = dustFor( opp, tier, elite, paid );
		cc.addDust( dust );
		GLog.p( Messages.get( WndDuel.class, "r_dust", dust ) );
		if ( paid ) rollRelic( opp, tier, elite );
		pickCard( opp, tier );
	}

	private static void rollRelic( Opponents.Opp opp, int tier, boolean elite ) {
		CardCollection cc = CardCollection.INSTANCE;
		boolean guaranteed = opp.boss && cc.firstBossWin( opp.id, tier );
		float chance = opp.boss ? 0.35f + 0.1f * tier : elite ? 0.25f + 0.1f * tier : 0f;
		if ( !guaranteed && RND.nextFloat() >= chance ) return;
		ArrayList<String> pool = cc.unownedRelics();
		if ( pool.isEmpty() ) {
			cc.addDust( 40 );
			GLog.p( Messages.get( WndDuel.class, "r_dust", 40 ) );
			return;
		}
		String id = pool.get( RND.nextInt( pool.size() ) );
		cc.giveRelic( id );
		GLog.p( Messages.get( WndDuel.class, "got_relic", Relics.name( id ) ) );
	}

	private static void loot( Hero hero, Opponents.Opp opp, int tier, boolean elite ) {
		float mult = Opponents.REWARD_MULT[tier] * ( opp.boss ? 2.5f : 1f ) * ( elite ? Opponents.ELITE_REWARD : 1f );
		if ( CardCollection.INSTANCE.activeRelics( CardCollection.heroKey() ).contains( "purse" ) ) mult *= 1.3f;
		Gold base = new Gold();
		base.random();
		BigInteger gold = Big.round( Big.dec( base.quantity() ).multiply( Big.dec( 2.0 * mult ) ) ).max( BigInteger.ONE );
		new Gold( gold ).doPickUp( hero );
		BigInteger en = Big.of( Math.max( 1, Math.round( ( 5 + Dungeon.depth * 2 ) * mult ) ) );
		Dungeon.energy = Dungeon.energy.add( en );
		GLog.p( Messages.get( WndDuel.class, "r_energy", en.toString() ) );
		int items = ( opp.boss ? 2 : 0 ) + ( elite ? 1 : 0 ) + 1 + tier / 2;
		for (int i = 0; i < items; i++) {
			Item it = Generator.random();
			if ( it != null ) {
				it.identify();
				if ( !it.doPickUp( hero ) ) Dungeon.level.drop( it, hero.pos );
				GLog.p( Messages.get( WndDuel.class, "r_item", it.name() ) );
			}
		}
		switch ( RND.nextInt( 4 ) ) {
			case 0: Buff.prolong( hero, Haste.class, 20f + 10f * tier ); break;
			case 1: Buff.affect( hero, Barrier.class ).incShield( Big.round( Big.dec( hero.HT ).multiply( Big.dec( 0.15 + 0.1 * tier ) ) ).max( BigInteger.ONE ) ); break;
			case 2: Buff.prolong( hero, Recharging.class, 20f + 10f * tier ); break;
			default: Buff.prolong( hero, Invisibility.class, 15f + 5f * tier ); break;
		}
		GLog.p( Messages.get( WndDuel.class, "r_buff" ) );
		if ( tier >= 1 && RND.nextFloat() < Math.min( 0.9f, 0.15f * tier * ( opp.boss ? 2 : 1 ) * ( elite ? 1.3f : 1f ) ) ) {
			new ScrollOfUpgrade().identify().doPickUp( hero );
			GLog.p( Messages.get( WndDuel.class, "r_upgrade" ) );
		}
	}

	public static void pickCard( Opponents.Opp opp, int tier ) {
		float[] w = { 55 - tier * 8, 30, 12 + tier * 4 + ( opp.boss ? 8 : 0 ), 3 + tier * 2 + ( opp.boss ? 6 : 0 ) };
		final ArrayList<Card> offer = new ArrayList<>();
		int tries = 0;
		while ( offer.size() < 3 ) {
			Card c = Cards.pick( w, true, CardCollection.heroKey() );
			tries++;
			if ( !offer.contains( c ) || tries > 60 ) offer.add( c );
		}
		StringBuilder msg = new StringBuilder( Messages.get( WndDuel.class, "pick_body" ) );
		String[] names = new String[4];
		for (int i = 0; i < 3; i++) {
			Card c = offer.get( i );
			msg.append( "\n\n" ).append( c.name() ).append( " [" ).append( c.costText() ).append( "] " ).append( c.rarityName() ).append( ": " ).append( c.desc() );
			names[i] = c.name();
		}
		final int skipDust = 3 + 2 * tier;
		names[3] = Messages.get( WndDuel.class, "skip_dust", skipDust );
		GameScene.show( new WndOptions( Messages.get( WndDuel.class, "pick_title" ), msg.toString(), names ) {
			@Override
			protected void onSelect( int index ) {
				if ( index < 3 ) {
					Card c = offer.get( index );
					CardCollection.INSTANCE.add( c.id );
					GLog.p( Messages.get( WndDuel.class, "got_card", c.name() ) );
				} else {
					CardCollection.INSTANCE.addDust( skipDust );
					GLog.p( Messages.get( WndDuel.class, "r_dust", skipDust ) );
				}
			}
		} );
	}

	public static void openPack( int tier ) {
		StringBuilder msg = new StringBuilder( Messages.get( WndDuel.class, "pack_body" ) );
		for (String id : Cards.pack( 3, tier, CardCollection.heroKey() )) {
			Card c = Cards.get( id );
			boolean isNew = CardCollection.INSTANCE.add( id );
			msg.append( "\n" ).append( c.name() ).append( " [" ).append( c.costText() ).append( "] " ).append( c.rarityName() );
			if ( isNew ) msg.append( " " ).append( Messages.get( WndDuel.class, "new_card" ) );
		}
		GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage( msg.toString() ) );
	}
}
