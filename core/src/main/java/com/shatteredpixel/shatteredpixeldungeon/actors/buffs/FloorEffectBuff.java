package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class FloorEffectBuff extends TimescaleBuff implements DamageAmplificationBuff {

	{
		type = buffType.NEGATIVE;
		revivePersists = true;
	}

	private FloorMod.Effect effect = FloorMod.Effect.HEAVY_AIR;

	public FloorEffectBuff set( FloorMod.Effect effect ){
		this.effect = effect;
		return this;
	}

	@Override
	public boolean act(){
		if (Dungeon.level == null || FloorMod.effectOf( Dungeon.level ) != effect){
			detach();
			return true;
		}
		if (effect == FloorMod.Effect.FAMINE && target != null){
			Hunger hunger = target.buff( Hunger.class );
			if (hunger != null) hunger.affectHunger( -1f );
		}
		spend( TICK );
		return true;
	}

	@Override
	public float speedFactor(){
		return effect == FloorMod.Effect.HEAVY_AIR ? 0.8f : 1f;
	}

	@Override
	public double damageMultiplier(){
		return effect == FloorMod.Effect.FRAIL ? 1.25 : 1.0;
	}

	@Override
	public int icon(){
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon( com.watabou.noosa.Image icon ){
		icon.hardlight( 0xAA55FF );
	}

	@Override
	public String toString(){
		return Messages.get( FloorMod.class, "effect_" + effect.name().toLowerCase() + "_name" );
	}

	@Override
	public String desc(){
		return Messages.get( FloorMod.class, "effect_" + effect.name().toLowerCase() + "_desc" );
	}

	private static final String EFFECT = "fe_effect";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( EFFECT, effect.name() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		try {
			effect = FloorMod.Effect.valueOf( bundle.getString( EFFECT ) );
		} catch (Exception e){
			effect = FloorMod.Effect.HEAVY_AIR;
		}
	}
}
