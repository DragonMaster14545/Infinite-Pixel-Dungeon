package com.shatteredpixel.shatteredpixeldungeon.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.fishingrods.FishingRod;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.math.BigInteger;
import java.util.ArrayList;

public class RarityAscension extends InventorySpell {

	private static final long[] FIRST_STEPS = { 45L, 95L, 175L, 200L };

	{
		image = ItemSpriteSheet.ASCENSION;
	}

	public static long need( int step ) {
		if ( step < FIRST_STEPS.length ) return FIRST_STEPS[step];
		return 200L << Math.min( step - 3, 50 );
	}

	public static boolean eligible( Item item ) {
		return ( item instanceof Weapon || item instanceof Armor || item instanceof Ring || item instanceof Artifact
				|| item instanceof Wand || item instanceof FishingRod )
				&& item.rarity != Rarity.NONE && item.rarity.ordinal() > 0;
	}

	public static Rarity next( Rarity current ) {
		if ( current == Rarity.NONE || current.ordinal() == 0 ) return null;
		return Rarity.values()[current.ordinal() - 1];
	}

	private static String name( Rarity rarity ) {
		return rarity == null ? "" : rarity.trueName;
	}

	@Override
	protected boolean usableOnItem( Item item ) {
		return !item.levelRarity && eligible( item );
	}

	@Override
	protected void onItemSelected( Item item ) {
		if ( !usableOnItem( item ) ) {
			GLog.w( Messages.get( this, "ineligible" ) );
			return;
		}
		item.levelRarity = true;
		item.rlStep = 0;
		item.rlKills = 0;
		item.rlTotal = 0;
		GLog.p( Messages.get( this, "activated", item.name(), need( 0 ) ) );
		curUser.sprite.emitter().start( Speck.factory( Speck.UP ), 0.2f, 10 );
	}

	public static String info( Item item ) {
		Rarity next = next( item.rarity );
		if ( next == null ) {
			return Messages.get( RarityAscension.class, "info_max", item.rlStep, item.rlTotal );
		}
		return Messages.get( RarityAscension.class, "info", item.rlStep, name( item.rarity ), name( next ) );
	}

	public static float barFraction( Item item ) {
		if ( next( item.rarity ) == null ) return 1f;
		long need = need( item.rlStep );
		return need <= 0 ? 1f : Math.max( 0f, Math.min( 1f, item.rlKills / (float) need ) );
	}

	public static String barText( Item item ) {
		if ( next( item.rarity ) == null ) return Messages.get( RarityAscension.class, "bar_max", item.rlStep, item.rlTotal );
		return Messages.get( RarityAscension.class, "bar", item.rlStep, item.rlKills, need( item.rlStep ) );
	}

	public static int barColor( Item item ) {
		Rarity next = next( item.rarity );
		int c = ( next == null ? item.rarity : next ).color & 0xFFFFFF;
		return c == 0xFFFFFF ? 0xFFD700 : c;
	}

	public static void carry( Item from, Item to ) {
		if ( from == null || to == null ) return;
		to.levelRarity = from.levelRarity;
		to.rlStep = from.rlStep;
		to.rlKills = from.rlKills;
		to.rlTotal = from.rlTotal;
	}

	public static void onKill() {
		Hero hero = Dungeon.hero;
		if ( hero == null ) return;
		ArrayList<Item> tracked = new ArrayList<>();
		for (Item item : hero.belongings.getEquippedArray()) {
			if ( item != null && item.levelRarity ) tracked.add( item );
		}
		for (Wand wand : hero.belongings.getAllItems( Wand.class )) {
			if ( wand.levelRarity ) tracked.add( wand );
		}
		for (FishingRod rod : hero.belongings.getAllItems( FishingRod.class )) {
			if ( rod.levelRarity ) tracked.add( rod );
		}
		for (Item item : tracked) {
			if ( item instanceof EquipableItem && !( (EquipableItem) item ).isEquipped( hero ) ) continue;
			item.rlTotal++;
			Rarity next = next( item.rarity );
			if ( next == null ) continue;
			item.rlKills++;
			while ( next != null && item.rlKills >= need( item.rlStep ) ) {
				item.rlKills -= need( item.rlStep );
				item.rlStep++;
				item.rarity = next;
				GLog.p( Messages.get( RarityAscension.class, "ascended", item.name(), name( next ) ) );
				hero.sprite.emitter().start( Speck.factory( Speck.UP ), 0.2f, 10 );
				next = next( item.rarity );
			}
			if ( next == null ) item.rlKills = 0;
			Item.updateQuickslot();
		}
	}

	@Override
	public BigInteger value() {
		return BigInteger.valueOf( 120 ).multiply( quantity );
	}

	@Override
	public BigInteger energyVal() {
		return BigInteger.valueOf( 24 ).multiply( quantity );
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs = new Class[]{ Raritize.class, ScrollOfUpgrade.class };
			inQuantity = new int[]{ 1, 1 };

			cost = 150;

			output = RarityAscension.class;
			outQuantity = 1;
		}
	}
}
