package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

import java.math.BigInteger;

public class Reaping extends Weapon.Enchantment {

	private static ItemSprite.Glowing COLOR = new ItemSprite.Glowing( 0x8844AA );

	@Override
	public BigInteger proc( Weapon weapon, Char attacker, Char defender, BigInteger damage ) {
		EnchantBuffs.Souls souls = Buff.affect( attacker, EnchantBuffs.Souls.class );
		if ( souls.count >= 5 ) {
			souls.count = 0;
			BigInteger heal = EnchantBuffs.pct( damage, 0.6 * procChanceMultiplier( attacker ) ).min( attacker.HT.subtract( attacker.HP ) );
			damage = damage.add( EnchantBuffs.pct( damage, 0.5 ) );
			if ( heal.signum() > 0 && attacker.isAlive() ) {
				attacker.HP = attacker.HP.add( heal );
				attacker.sprite.showStatusWithIcon( CharSprite.POSITIVE, heal.toString(), FloatingText.HEALING );
			}
		} else if ( EnchantBuffs.kills( defender, damage ) ) {
			souls.count++;
		}
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return COLOR;
	}
}
