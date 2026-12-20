package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundle;
import java.math.BigInteger;

public class GlyphTracker extends Buff {

	private boolean active() {
		return recoil.signum() > 0 || pool.signum() > 0 || idle >= 3 || steps > 0;
	}

	@Override
	public int icon() {
		return active() ? BuffIndicator.MOMENTUM : BuffIndicator.NONE;
	}

	@Override
	public String iconTextDisplay() {
		return steps > 0 ? String.valueOf( steps ) : "";
	}

	@Override
	public String name() {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc() {
		StringBuilder d = new StringBuilder( Messages.get( this, "desc" ) );
		if ( recoil.signum() > 0 ) d.append( "\n\n" ).append( Messages.get( this, "recoil", recoil.toString() ) );
		if ( pool.signum() > 0 ) d.append( "\n\n" ).append( Messages.get( this, "siphon", pool.toString() ) );
		if ( idle >= 3 ) d.append( "\n\n" ).append( Messages.get( this, "patience" ) );
		if ( steps > 0 ) d.append( "\n\n" ).append( Messages.get( this, "stride", steps, Messages.decimalFormat( "#.##", 6f * steps ) ) );
		return d.toString();
	}

	public BigInteger recoil = BigInteger.ZERO;
	public BigInteger pool = BigInteger.ZERO;
	public int idle = 0;
	public int steps = 0;
	public int lastPos = -1;
	public BigInteger lastHP = BigInteger.ZERO;
	public float lastMirage = -100f;

	public static GlyphTracker get( Char ch ) {
		return Buff.affect( ch, GlyphTracker.class );
	}

	public static void attach( Char ch ) {
		if ( ch != null && ch.buff( GlyphTracker.class ) == null ) get( ch );
	}

	public static boolean has( Char ch, Class<? extends Armor.Glyph> type ) {
		if ( !( ch instanceof Hero ) ) return false;
		Armor armor = ( (Hero) ch ).belongings.armor();
		if ( armor == null || armor.glyph == null || ch.buff( MagicImmune.class ) != null ) return false;
		if ( armor.glyph instanceof Constellation ) return ( (Constellation) armor.glyph ).holds( type );
		return armor.glyph.getClass() == type;
	}

	public static BigInteger onAttack( Hero hero, Char enemy, BigInteger damage ) {
		GlyphTracker t = hero.buff( GlyphTracker.class );
		if ( t == null ) return damage;
		if ( t.recoil.signum() > 0 && has( hero, Recoil.class ) ) {
			BigInteger burst = t.recoil;
			t.recoil = BigInteger.ZERO;
			Recoil.release( hero, enemy, burst );
			damage = damage.add( burst );
		}
		if ( t.steps > 0 && has( hero, Stride.class ) ) {
			damage = damage.add( Big.round( Big.dec( damage ).multiply( Big.dec( 0.06 * t.steps ) ) ) );
			t.steps = 0;
		}
		return damage;
	}

	@Override
	public boolean act() {
		if ( !( target instanceof Hero ) ) {
			spend( 1f );
			return true;
		}
		Hero hero = (Hero) target;
		boolean moved = lastPos != -1 && hero.pos != lastPos;
		boolean hurt = lastHP.signum() > 0 && hero.HP.compareTo( lastHP ) < 0;

		if ( has( hero, Stride.class ) ) {
			steps = moved ? Math.min( steps + 1, 6 ) : 0;
		} else {
			steps = 0;
		}

		if ( has( hero, Patience.class ) ) {
			if ( moved || hurt ) {
				idle = 0;
			} else if ( ++idle >= 3 ) {
				Patience.reward( hero );
			}
		} else {
			idle = 0;
		}

		if ( pool.signum() > 0 ) {
			if ( has( hero, Siphon.class ) ) {
				BigInteger tick = pool.divide( BigInteger.TEN ).max( BigInteger.ONE ).min( pool );
				BigInteger heal = tick.min( hero.HT.subtract( hero.HP ) );
				if ( heal.signum() > 0 && hero.isAlive() ) {
					hero.HP = hero.HP.add( heal );
					hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, heal.toString(), FloatingText.HEALING );
					pool = pool.subtract( tick );
				}
			} else {
				pool = BigInteger.ZERO;
			}
		}

		lastPos = hero.pos;
		lastHP = hero.HP;
		spend( 1f );
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		Big.put( bundle, "recoil", recoil );
		Big.put( bundle, "pool", pool );
		bundle.put( "idle", idle );
		bundle.put( "steps", steps );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		recoil = Big.getBig( bundle, "recoil" );
		pool = Big.getBig( bundle, "pool" );
		idle = bundle.getInt( "idle" );
		steps = bundle.getInt( "steps" );
	}
}
