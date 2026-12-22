package com.shatteredpixel.shatteredpixeldungeon.items.spells;



import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Constellation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class ConstellationInfusion extends InventorySpell {
	
	{
		image = ItemSpriteSheet.GALACTIC_INFUSION;

		talentFactor = 2;
		talentChance = 1/(float) Recipe.OUT_QUANTITY;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		if (!(item instanceof Armor)) return false;
		Armor.Glyph current = ((Armor) item).glyph;
		return !(current instanceof Constellation) || ((Constellation) current).canAddSocket();
	}

	@Override
	protected void onItemSelected(Item item) {

		Armor armor = (Armor) item;

		if (armor.glyph instanceof Constellation) {
			Constellation c = (Constellation) armor.glyph;
			c.addSocket();
			armor.inscribe(c);
			GLog.p(Messages.get(this, "socket_added", c.capacity()));
		} else {
			Armor.Glyph old = armor.glyph;
			Constellation c = Constellation.empty();
			if (Constellation.socketable(old)) c.insert(old);
			armor.inscribe(c);
			GLog.p(Messages.get(this, "constellated", c.capacity()));
		}
		curUser.sprite.emitter().start(Speck.factory(Speck.QUESTION), 0.2f, 10);
	}
	
	@Override
	public BigInteger value() {
		return Big.trunc((Big.dec(60).multiply((Big.div(Big.dec(quantity), Big.dec((float) Recipe.OUT_QUANTITY))))));
	}

	@Override
	public BigInteger energyVal() {
		return Big.trunc((Big.dec(12).multiply((Big.div(Big.dec(quantity), Big.dec((float) Recipe.OUT_QUANTITY))))));
	}
	
	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

		private static final int OUT_QUANTITY = 4;

		{
			inputs =  new Class[]{ScrollOfUpgrade.class, ScrollOfRemoveCurse.class};
			inQuantity = new int[]{1, 1};
			
			cost = 75;
			
			output = ConstellationInfusion.class;
			outQuantity = OUT_QUANTITY;
		}
		
	}
}
