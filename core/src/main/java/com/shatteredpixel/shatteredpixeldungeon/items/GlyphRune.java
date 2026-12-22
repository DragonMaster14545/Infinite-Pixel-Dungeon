package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Constellation;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.math.BigInteger;
import java.util.ArrayList;

public class GlyphRune extends Item {

	public static final String AC_INSERT = "INSERT";

	{
		image = ItemSpriteSheet.STONE_ENCHANT;
		stackable = false;
		defaultAction = AC_INSERT;
	}

	private Armor.Glyph glyph;
	private boolean rolled = false;

	public static GlyphRune of( Armor.Glyph g ) {
		GlyphRune rune = new GlyphRune();
		rune.glyph = g;
		rune.rolled = true;
		return rune;
	}

	private static ArrayList<Class<?>> pool;

	private static ArrayList<Class<?>> pool() {
		if ( pool == null ) {
			ArrayList<Class<?>> list = new ArrayList<>();
			ArrayList<Class<?>[]> arrays = new ArrayList<>();
			arrays.add( Armor.Glyph.common );
			arrays.add( Armor.Glyph.uncommon );
			arrays.add( Armor.Glyph.rare );
			for (Class<?>[] arr : arrays) {
				for (Class<?> c : arr) {
					if ( list.contains( c ) || c == Constellation.class ) continue;
					Armor.Glyph g = (Armor.Glyph) Reflection.newInstance( c );
					if ( g != null && Constellation.socketable( g ) ) list.add( c );
				}
			}
			pool = list;
		}
		return pool;
	}

	public Armor.Glyph glyph() {
		if ( !rolled ) {
			rolled = true;
			ArrayList<Class<?>> list = pool();
			if ( !list.isEmpty() ) {
				glyph = (Armor.Glyph) Reflection.newInstance( list.get( Random.Int( list.size() ) ) );
			}
		}
		return glyph;
	}

	private String glyphName() {
		Armor.Glyph g = glyph();
		return g == null ? "" : Messages.titleCase( g.name( Messages.get( Constellation.class, "glyph_word" ) ) );
	}

	@Override
	public String name() {
		return Messages.get( this, "name", glyphName() );
	}

	@Override
	public String desc() {
		Armor.Glyph g = glyph();
		return Messages.get( this, "desc" ) + ( g == null ? "" : "\n\n" + g.desc() );
	}

	@Override
	public ItemSprite.Glowing glowing() {
		Armor.Glyph g = glyph();
		return g == null ? null : g.glowing();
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
		return BigInteger.valueOf( 120 ).multiply( quantity );
	}

	@Override
	public BigInteger energyVal() {
		return BigInteger.valueOf( 8 ).multiply( quantity );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_INSERT );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if ( action.equals( AC_INSERT ) ) {
			curUser = hero;
			curItem = this;
			GameScene.selectItem( selector );
		}
	}

	private boolean fits( Item item ) {
		if ( !( item instanceof Armor ) ) return false;
		Armor.Glyph g = ( (Armor) item ).glyph;
		Armor.Glyph rune = glyph();
		return rune != null && g instanceof Constellation && ( (Constellation) g ).canInsert( rune );
	}

	public boolean insertInto( Armor armor, Hero hero ) {
		if ( !fits( armor ) ) return false;
		Constellation c = (Constellation) armor.glyph;
		Armor.Glyph rune = glyph();
		if ( rune == null || !c.insert( rune ) ) return false;
		armor.inscribe( c );
		return true;
	}

	private final WndBag.ItemSelector selector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get( GlyphRune.class, "prompt" );
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return null;
		}

		@Override
		public boolean itemSelectable( Item item ) {
			return fits( item );
		}

		@Override
		public void onSelect( Item item ) {
			if ( item == null || !( curItem instanceof GlyphRune ) ) return;
			GlyphRune rune = (GlyphRune) curItem;
			if ( !( item instanceof Armor ) || !rune.insertInto( (Armor) item, curUser ) ) {
				GLog.w( Messages.get( GlyphRune.class, "no_fit" ) );
				return;
			}
			rune.detach( curUser.belongings.backpack );
			GLog.p( Messages.get( GlyphRune.class, "inserted", rune.glyphName(), item.name() ) );
			Sample.INSTANCE.play( Assets.Sounds.READ );
			curUser.spend( 1f );
			curUser.busy();
			curUser.sprite.operate( curUser.pos );
			Invisibility.dispel();
		}
	};

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if ( rolled ) bundle.put( "glyph", glyph );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if ( bundle.contains( "glyph" ) ) {
			glyph = (Armor.Glyph) bundle.get( "glyph" );
			rolled = true;
		}
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		{
			inputs = new Class[]{ ScrollOfTransmutation.class };
			inQuantity = new int[]{ 1 };
			cost = 10;
			output = GlyphRune.class;
			outQuantity = 1;
		}
	}
}
