package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Constellation extends Armor.Glyph {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x220044 );

	private final ArrayList<Armor.Glyph> additional = new ArrayList<>();
	private int capacity = 3;
	private boolean unrolled = true;

	public Constellation() {
	}

	private List<Armor.Glyph> list() {
		if ( unrolled ) {
			unrolled = false;
			int fill = Random.chances( new float[]{ 0, 70, 30 } );
			for (int i = 0; i < fill; i++) {
				Armor.Glyph g = Armor.Glyph.random( Constellation.class );
				if ( canInsert( g ) ) additional.add( g );
			}
		}
		return additional;
	}

	public static Constellation empty() {
		Constellation c = new Constellation();
		c.unrolled = false;
		return c;
	}

	public int capacity() {
		return Math.max( capacity, list().size() );
	}

	public int used() {
		return list().size();
	}

	public int free() {
		return capacity() - used();
	}

	public List<Armor.Glyph> sockets() {
		return Collections.unmodifiableList( list() );
	}

	public boolean canAddSocket() {
		return capacity() < 12;
	}

	public boolean addSocket() {
		if ( !canAddSocket() ) return false;
		capacity = capacity() + 1;
		return true;
	}

	public static boolean socketable( Armor.Glyph g ) {
		if ( g == null || g.curse() || g instanceof Constellation ) return false;
		Class<?> c = g.getClass();
		return !( c == Stone.class || c == Flow.class || c == Obfuscation.class || c == Swiftness.class
				|| c == Camouflage.class || c == AntiMagic.class || c == Brimstone.class || c == Frostbite.class );
	}

	public boolean canInsert( Armor.Glyph g ) {
		if ( !socketable( g ) || free() <= 0 ) return false;
		return !holds( g.getClass() );
	}

	public boolean insert( Armor.Glyph g ) {
		if ( !canInsert( g ) ) return false;
		list().add( g );
		return true;
	}

	public Armor.Glyph remove( int index ) {
		if ( index < 0 || index >= list().size() ) return null;
		return list().remove( index );
	}

	public Constellation set( Armor.Glyph... glyphs ) {
		unrolled = false;
		additional.clear();
		for (Armor.Glyph g : glyphs) {
			if ( socketable( g ) ) additional.add( g );
		}
		capacity = Math.max( 3, additional.size() );
		return this;
	}

	public boolean holds( Class<? extends Armor.Glyph> type ) {
		for (Armor.Glyph g : list()) {
			if ( g.getClass() == type ) return true;
		}
		return false;
	}

	@Override
	public BigInteger proc( Armor armor, Char attacker, Char defender, BigInteger damage ) {
		for (Armor.Glyph g : list()) {
			damage = g.proc( armor, attacker, defender, damage );
		}
		return damage;
	}

	@Override
	public String desc() {
		StringBuilder desc = new StringBuilder( Messages.get( this, "desc" ) );
		desc.append( "\n\n" ).append( Messages.get( Constellation.class, "sockets", used(), capacity() ) );
		for (Armor.Glyph g : list()) {
			desc.append( "\n_" ).append( Messages.titleCase( g.name( Messages.get( Constellation.class, "glyph_word" ) ) ) ).append( "_" );
		}
		if ( free() > 0 ) {
			desc.append( "\n" ).append( Messages.get( Constellation.class, "empty", free() ) );
		}
		return desc.toString();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "additional", list() );
		bundle.put( "capacity", capacity() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		unrolled = false;
		additional.clear();
		for (Bundlable b : bundle.getCollection( "additional" )) {
			additional.add( (Armor.Glyph) b );
		}
		capacity = Math.max( bundle.contains( "capacity" ) ? bundle.getInt( "capacity" ) : 3, list().size() );
	}
}
