/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * Experienced Pixel Dungeon
 * Copyright (C) 2019-2024 Trashbox Bobylev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;



import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.GearEnhance;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigDecimal;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Arrays;

public class Artifact extends KindofMisc {

	protected Buff passiveBuff;
	protected Buff activeBuff;

	//level is used internally to track upgrades to artifacts, size/logic varies per artifact.
	//already inherited from item superclass
	//exp is used to count progress towards levels for some artifacts
	protected BigInteger exp = BigInteger.ZERO;
	//levelCap is the artifact's maximum level
	protected int levelCap = 0;

	//the current artifact charge
	protected BigInteger charge = BigInteger.ZERO;
	//the build towards next charge, usually rolls over at 1.
	//better to keep charge as an int and use a separate float than casting.
	protected double partialCharge = 0;
	//the maximum charge, varies per artifact, not all artifacts use this.
	public BigInteger chargeCap = BigInteger.ZERO;

	//used by some artifacts to keep track of duration of effects or cooldowns to use.
	protected int cooldown = 0;



	public Artifact() {
		super();
	}
	@Override
	public boolean doEquip( final Hero hero ) {

		if (!allowMultiple() && Arrays.stream(hero.belongings.getMiscsArray()).filter(misc -> misc.getClass() == this.getClass()).count() > 1) {

			GLog.w( Messages.get(Artifact.class, "cannot_wear_two") );
			return false;

		} else {

			if (super.doEquip( hero )){

				identify();
				return true;

			} else {

				return false;

			}

		}

	}

	public boolean allowMultiple() {
		return false;
	}

	public void activate( Char ch ) {
		if (passiveBuff != null){
			if (passiveBuff.target != null) passiveBuff.detach();
			passiveBuff = null;
		}
		passiveBuff = passiveBuff();
		passiveBuff.attachTo(ch);
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {

			if (passiveBuff != null) {
				if (passiveBuff.target != null) passiveBuff.detach();
				passiveBuff = null;
			}

			return true;

		} else {

			return false;

		}
	}

	@Override
	public boolean isUpgradable() {
        return (level().compareTo(BigInteger.valueOf(levelCap)) >= 0);
    }

	@Override
	public BigInteger visiblyUpgraded() {
		return levelKnown ? Big.round(Big.div(Big.dec((level().multiply(BigInteger.TEN))), Big.dec((float)levelCap))): BigInteger.ZERO;
	}

	@Override
	public BigInteger buffedVisiblyUpgraded() {
		return visiblyUpgraded();
	}

	@Override
	public BigInteger buffedLvl() {
		//level isn't affected by buffs/debuffs
		return level();
	}

	//transfers upgrades from another artifact, transfer level will equal the displayed level
	public void transferUpgrade(int transferLvl) {
		upgrade(Big.roundD((transferLvl*levelCap)/10f));
	}

	@Override
	public String info() {
		if (cursed && cursedKnown && !isEquipped( Dungeon.hero )) {
			return super.info() + "\n\n" + Messages.get(Artifact.class, "curse_known");
			
		} else if (!isIdentified() && cursedKnown && !isEquipped( Dungeon.hero)) {
			return super.info() + "\n\n" + Messages.get(Artifact.class, "not_cursed");
			
		} else {
			return super.info();
			
		}
	}

	@Override
	public String status() {
		
		//if the artifact isn't IDed, or is cursed, don't display anything
		if (!isIdentified() || cursed){
			return null;
		}

		//display the current cooldown
		if (cooldown != 0)
			return Messages.format( "%d", cooldown );

		//display as percent
		if ((getChargeCap().compareTo(BigInteger.valueOf(100)) == 0))
			return Messages.format( "%d%%", charge );

		//display as #/#
		if ((getChargeCap().compareTo(BigInteger.ZERO) > 0))
			return Messages.format( "%d/%d", charge, getChargeCap());

		//if there's no cap -
		//- but there is charge anyway, display that charge
		if ((charge.compareTo(BigInteger.ZERO) != 0))
			return Messages.format( "%d", charge );

		//otherwise, if there's no charge, return null.
		return null;
	}

	@Override
	public Item random() {
		//always +0
		
		//30% chance to be cursed
		if (Random.Float() < 0.3f) {
			cursed = true;
		}
		return this;
	}

	@Override
	public BigInteger value() {
		BigInteger price = BigInteger.valueOf(100);
		if ((level().compareTo(BigInteger.ZERO) > 0))
			price = price.add((BigInteger.valueOf(20).multiply(visiblyUpgraded())));
		if (cursed && cursedKnown) {
			price = price.divide(BigInteger.valueOf(2));
		}
		if ((price.compareTo(BigInteger.ONE) < 0)) {
			price = BigInteger.ONE;
		}
		return price.multiply(getRarityMultiplier());
	}


	protected ArtifactBuff passiveBuff() {
		return null;
	}

	protected ArtifactBuff activeBuff() {return null; }
	
	public void charge(Hero target, float amount){
		//do nothing by default;
	}

	protected void addPartialCharge( double amount, BigInteger cap ){
		if (Double.isNaN( amount ) || amount <= 0) return;
		partialCharge += amount;
		takePartialCharge( cap );
	}

	protected void takePartialCharge( BigInteger cap ){
		if (Double.isNaN( partialCharge ) || partialCharge < 0) partialCharge = 0;
		if (Double.isInfinite( partialCharge )) partialCharge = Double.MAX_VALUE;
		if (partialCharge >= 1) {
			double whole = Math.floor( partialCharge );
			BigInteger add = new BigDecimal( whole ).toBigInteger();
			if (cap != null) {
				add = add.min( cap.subtract( charge ).max( BigInteger.ZERO ) );
			}
			charge = charge.add( add );
			partialCharge -= whole;
			if (partialCharge < 0 || whole >= 9007199254740992d) partialCharge = 0;
		}
		if (cap != null && charge.compareTo( cap ) >= 0) {
			partialCharge = 0;
		}
	}

	public BigInteger getChargeCap() {
		return GearEnhance.artifactCap( this, chargeCap.multiply(getRarityMultiplier()) );
	}

	public void setChargeCap(BigInteger chargeCap) {
		this.chargeCap = chargeCap;
	}

	public class ArtifactBuff extends Buff {

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && Dungeon.hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}

		public BigInteger itemLevel() {
			return level();
		}

		public boolean isCursed() {
			return target.buff(MagicImmune.class) == null && cursed;
		}

		public void charge(Hero target, float amount){
			Artifact.this.charge(target, amount);
		}

	}
	
	private static final String EXP = "exp";
	private static final String CHARGE = "charge";
	private static final String PARTIALCHARGE = "partialcharge";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		Big.put(bundle, EXP, exp);
		Big.put(bundle, CHARGE, charge);
		bundle.put( PARTIALCHARGE , partialCharge );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		exp = BigInteger.valueOf(bundle.getInt( EXP ));
		charge = Big.getBig(bundle, CHARGE);
		partialCharge = bundle.getFloat( PARTIALCHARGE );
	}
}
