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

package com.shatteredpixel.shatteredpixeldungeon.items.rings;



import com.shatteredpixel.shatteredpixeldungeon.Modifiers;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.GearEnhance;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EnhancedRings;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemStatusHandler;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Objects;

public class Ring extends KindofMisc {
	
	protected Buff buff;

	public static final BigInteger MAX_BONUS = BigInteger.valueOf(200_000_000_000L);
	protected static final double MAX_MULTIPLIER = 1e9d;

	protected static float scaledBonus( BigInteger bonus, double perPoint ){
		double v = Big.dec(bonus).multiply(Big.dec(perPoint)).doubleValue();
		if (Double.isNaN(v)) return 0f;
		return (float)Math.min(v, MAX_MULTIPLIER);
	}

	private static final LinkedHashMap<String, Integer> gems = new LinkedHashMap<String, Integer>() {
		{
			put("garnet",ItemSpriteSheet.RING_GARNET);
			put("ruby",ItemSpriteSheet.RING_RUBY);
			put("topaz",ItemSpriteSheet.RING_TOPAZ);
			put("emerald",ItemSpriteSheet.RING_EMERALD);
			put("onyx",ItemSpriteSheet.RING_ONYX);
			put("tourmaline",ItemSpriteSheet.RING_TOURMALINE);
			put("sapphire",ItemSpriteSheet.RING_SAPPHIRE);
			put("amethyst",ItemSpriteSheet.RING_AMETHYST);
			put("quartz",ItemSpriteSheet.RING_QUARTZ);
			put("agate",ItemSpriteSheet.RING_AGATE);
			put("diamond",ItemSpriteSheet.RING_DIAMOND);
			put("opal",ItemSpriteSheet.RING_OPAL);
			put("magma",ItemSpriteSheet.RING_MAGMA);
			put("limestone",ItemSpriteSheet.RING_LIMESTONE);
            put("obsidian",ItemSpriteSheet.RING_OBSIDIAN);
		}
	};

	public void setIDReady(){
		levelsToID = -1;
	}
	
	private static ItemStatusHandler<Ring> handler;
	
	public String gem;
	
	//rings cannot be 'used' like other equipment, so they ID purely based on exp
	private float levelsToID = 1;
	
	@SuppressWarnings("unchecked")
	public static void initGems() {
		handler = new ItemStatusHandler<>( (Class<? extends Ring>[])Generator.Category.RING.classes, gems );
	}

	public static void clearGems(){
		handler = null;
	}
	
	public static void save( Bundle bundle ) {
		handler.save( bundle );
	}

	public static void saveSelectively( Bundle bundle, ArrayList<Item> items ) {
		handler.saveSelectively( bundle, items );
	}
	
	@SuppressWarnings("unchecked")
	public static void restore( Bundle bundle ) {
		handler = new ItemStatusHandler<>( (Class<? extends Ring>[])Generator.Category.RING.classes, gems, bundle );
	}
	
	public Ring() {
		super();
		reset();
	}

	//anonymous rings are always IDed, do not affect ID status,
	//and their sprite is replaced by a placeholder if they are not known,
	//useful for items that appear in UIs, or which are only spawned for their effects
	protected boolean anonymous = false;
	public void anonymize(){
		if (!isKnown()) image = ItemSpriteSheet.RING_HOLDER;
		anonymous = true;
	}
	
	public void reset() {
		super.reset();
		levelsToID = 1;
		if (handler != null && handler.contains(this)){
			image = handler.image(this);
			gem = handler.label(this);
		} else {
			image = ItemSpriteSheet.RING_GARNET;
			gem = "garnet";
		}
	}

	public void activate( Char ch ) {
		if (buff != null){
			buff.detach();
			buff = null;
		}
		buff = buff();
		buff.attachTo( ch );
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {

			if (buff != null) {
				buff.detach();
				buff = null;
			}

			return true;

		} else {

			return false;

		}
	}
	
	public boolean isKnown() {
		return anonymous || (handler != null && handler.isKnown( this ));
	}
	
	public void setKnown() {
		if (!anonymous) {
			if (!isKnown()) {
				handler.know(this);
			}

			if (Dungeon.hero.isAlive()) {
				Catalog.setSeen(getClass());
			}
		}
	}
	
	@Override
	public String name() {
		return isKnown() ? super.name() : Messages.get(Ring.class, gem);
	}

	@Override
	public String desc() {
		return isKnown() ? super.desc() : Messages.get(this, "unknown_desc");
	}
	
	@Override
	public String info(){

		//skip custom notes if anonymized and un-Ided
		String desc;
		if (anonymous && (handler == null || !handler.isKnown( this ))){
			desc = desc();

		//otherwise, check for item type note, rings can have either but not both
		} else if (Notes.findCustomRecord(customNoteID) == null) {
			Notes.CustomRecord note = Notes.findCustomRecord(getClass());
			if (note != null){
				//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
				desc = Messages.get(this, "custom_note", note.title().replace('_', 'ˍ')) + "\n\n" + super.info();
			} else {
				desc = super.info();
			}
		} else {
			desc = super.info();
		}

		if (cursed && isEquipped( Dungeon.hero )) {
			desc += "\n\n" + Messages.get(Ring.class, "cursed_worn");
			
		} else if (cursed && cursedKnown) {
			desc += "\n\n" + Messages.get(Ring.class, "curse_known");
			
		} else if (!isIdentified() && cursedKnown){
			desc += "\n\n" + Messages.get(Ring.class, "not_cursed");
			
		}
		
		if (isKnown()) {
			desc += "\n\n" + statsInfo();
		}
		
		return desc;
	}
	
	protected String statsInfo(){
		return "";
	}

	public String upgradeStat1(BigInteger level){
		return null;
	}

	public String upgradeStat2(BigInteger level){
		return null;
	}

	public String upgradeStat3(BigInteger level){
		return null;
	}
	
	@Override
	public Item upgrade() {
		super.upgrade();
		
		if (Dungeon.Int(3) == 0) {
			cursed = false;
		}
		
		return this;
	}
	
	@Override
	public boolean isIdentified() {
		return super.isIdentified() && isKnown();
	}
	
	@Override
	public Item identify( boolean byHero ) {
		setKnown();
		levelsToID = 0;
		return super.identify(byHero);
	}

	public boolean readyToIdentify(){
		return !isIdentified() && levelsToID <= 0;
	}
	
	@Override
	public Item random() {
		//+0: 66.67% (2/3)
		//+1: 26.67% (4/15)
		//+2: 6.67%  (1/15)
		int n = 1;
		if (Dungeon.Int(3) == 0) {
			n++;
			if (Dungeon.Int(5) == 0){
				n++;
			}
		}
		level(BigInteger.valueOf(n));

		return this;
	}
	
	public static HashSet<Class<? extends Ring>> getKnown() {
		return handler.known();
	}
	
	public static HashSet<Class<? extends Ring>> getUnknown() {
		return handler.unknown();
	}
	
	public static boolean allKnown() {
		return handler != null && handler.known().size() == Generator.Category.RING.classes.length;
	}
	
	@Override
	public BigInteger value() {
		BigInteger price = BigInteger.valueOf(75);
		if (cursed && cursedKnown) {
			price = price.divide(BigInteger.valueOf(2));
		}
		if (levelKnown) {
			if ((level().compareTo(BigInteger.ZERO) > 0)) {
				price = price.multiply(((level().add(BigInteger.ONE))));
			} else if ((level().compareTo(BigInteger.ZERO) < 0)) {
				price = price.divide(((BigInteger.ONE.subtract(level()))));
			}
		}
		if ((price.compareTo(BigInteger.ONE) < 0)) {
			price = BigInteger.ONE;
		}
		return price.multiply(getRarityMultiplier());
	}
	
	protected RingBuff buff() {
		return null;
	}

	private static final String LEVELS_TO_ID    = "levels_to_ID";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVELS_TO_ID, levelsToID );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		levelsToID = bundle.getFloat( LEVELS_TO_ID );
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		if (isIdentified() || !isEquipped(hero)) return;
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		//becomes IDed after 1 level
		levelsToID -= levelPercent;
		if (levelsToID <= 0){
			if (ShardOfOblivion.passiveIDDisabled()){
				if (levelsToID > -1){
					GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
				}
				setIDReady();
			} else {
				identify();
				GLog.p(Messages.get(Ring.class, "identify"));
				Badges.validateItemLevelAquired(this);
			}
		}
	}

	@Override
	public BigInteger buffedLvl() {
		BigInteger lvl = super.buffedLvl();
		if (Dungeon.hero.buff(EnhancedRings.class) != null){
			lvl = lvl.add(BigInteger.ONE);
		}
		return lvl;
	}

	public static BigInteger getBonusBig(Char target, Class<?extends RingBuff> type){
		if (target.buff(MagicImmune.class) != null) return BigInteger.ZERO;
		BigInteger bonus = BigInteger.ZERO;
		for (RingBuff buff : target.buffs(type)) {
			bonus = bonus.add(buff.level());
		}
		return bonus;
	}

	public static int getBonus(Char target, Class<?extends RingBuff> type){
		BigInteger bonus = getBonusBig(target, type);
		return Big.toInt(bonus.min(BigInteger.valueOf(Integer.MAX_VALUE)).max(BigInteger.valueOf(Integer.MIN_VALUE)));
	}

	public static BigInteger getBuffedBonus(Char target, Class<?extends RingBuff> type){
		if (target.buff(MagicImmune.class) != null) return BigInteger.ZERO;
		BigInteger bonus = BigInteger.ZERO;
		for (RingBuff buff : target.buffs(type)) {
			bonus = bonus.add(buff.buffedLvl());
		}
		return MAX_BONUS.min(Modifiers.ring(bonus));
	}

	//just used for ring descriptions
	public BigInteger soloBonus(){
		if (cursed){
			return (BigInteger.ZERO.min(Ring.this.level().subtract(BigInteger.valueOf(2))).multiply(getRarityMultiplier()));
		} else {
			return GearEnhance.ringBonus( Ring.this, (((Ring.this.level().add(BigInteger.ONE)).multiply(getRarityMultiplier()))));
		}
	}

	//just used for ring descriptions
	public BigInteger soloBuffedBonus(){
		if (cursed){
			return (BigInteger.ZERO.min(Ring.this.buffedLvl().subtract(BigInteger.valueOf(2))).multiply(getRarityMultiplier()));
		} else {
			return GearEnhance.ringBonus( Ring.this, (((Ring.this.buffedLvl().add(BigInteger.ONE)).multiply(getRarityMultiplier()))));
		}
	}

    public BigInteger soloVisualBonus(){
        if (cursed){
            return (BigInteger.ZERO.min(Ring.this.buffedLvl().subtract(BigInteger.valueOf(2))).multiply(getRarityMultiplier()));
        } else {
            return (Ring.this.buffedLvl().multiply(getRarityMultiplier()));
        }
    }

	//just used for ring descriptions
	public BigInteger combinedBonus(Hero hero){
		BigInteger bonus = BigInteger.ZERO;
		for (Ring ring : hero.belongings.rings.stream().filter(ring -> ring.getClass() == getClass()).toArray(Ring[]::new)) {
			bonus = bonus.add(ring.soloBonus());
		}
		for (Ring ring : hero.belongings.miscs.stream().filter(item -> item instanceof Ring ).filter(ring -> ring.getClass() == getClass()).toArray(Ring[]::new)) {
			bonus = bonus.add(ring.soloBonus());
		}
		return bonus;
	}

	//just used for ring descriptions
	public BigInteger combinedBuffedBonus(Hero hero){
		BigInteger bonus = BigInteger.ZERO;
		for (Ring ring : hero.belongings.rings.stream().filter(ring -> ring.getClass() == getClass()).toArray(Ring[]::new)) {
			System.out.println(ring);
			bonus = bonus.add(ring.soloBuffedBonus());
		}
		for (Ring ring : hero.belongings.miscs.stream().filter(item -> item instanceof Ring ).filter(ring -> ring.getClass() == getClass()).toArray(Ring[]::new)) {
			bonus = bonus.add(ring.soloBuffedBonus());
		}
		return bonus;
	}

	public class RingBuff extends Buff {

        @Override
        public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
if (target instanceof Hero && Dungeon.hero == null && cooldown() == 0 && target.cooldown() > 0) {
            spend( TICK );
}
            return true;
        }return false;
		}

		@Override
		public boolean act() {
			spend( TICK );
			return true;
		}

		public BigInteger level(){
			return Ring.this.soloBonus();
		}

		public BigInteger buffedLvl(){
			return Ring.this.soloBuffedBonus();
		}

	}
}
