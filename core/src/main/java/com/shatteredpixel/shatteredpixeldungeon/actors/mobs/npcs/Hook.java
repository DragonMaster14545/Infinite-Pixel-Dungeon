/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2019-2024 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;



import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.FishingHook;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HookSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;

public class Hook extends NPC {
    public int tries;
    public int owner = 0;
    public ArrayList<Item> items = new ArrayList<>();
    public int tier = 1;
    public BigInteger power = BigInteger.ZERO;
    public BigInteger level = BigInteger.ZERO;

    {
        spriteClass = HookSprite.class;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.STATIC);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("tries", tries);
        bundle.put("owner", owner);
        bundle.put("items", items);
        bundle.put("tier", tier);
        Big.put(bundle, "power", power);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        tries = bundle.getInt("tries");
        owner = bundle.getInt("owner");
        tier = bundle.getInt("tier");
        power = Big.getBig(bundle, "power");
        items = new ArrayList<>((Collection<Item>) ((Collection<?>) bundle.getCollection("items")));
    }

    @Override
    public CharSprite sprite() {
        HookSprite sprite = (HookSprite) super.sprite();
        sprite.linkVisuals(this);
        return sprite;
    }

    @Override
    public void updateSpriteState() {
        super.updateSpriteState();
        ((HookSprite)sprite).updateTier(tier);
        sprite.place(pos);
    }

    @Override
    public BigInteger defenseSkill(Char enemy ) {
        return BigInteger.valueOf(INFINITE_EVASION);
    }

    @Override
    public float speed() {
        return 2f;
    }

    @Override
    protected Char chooseEnemy() {
        return null;
    }

    @Override
    public void damage( BigInteger dmg, Object src ) {
    }

    @Override
    public boolean reset() {
        return true;
    }

    @Override
    protected void onAdd() {
        super.onAdd();
    }

    @Override
    protected boolean act() {
        if (!items.isEmpty()) {
            items.clear();
            new Flare(6, 20).color(0xFF0000, true).show(sprite, 3f);
            Sample.INSTANCE.play( Assets.Sounds.DEGRADE );
        }

        FishingHook.level = this.level;
        ArrayList<Item> bonus = FishingHook.tryForBonusDrop(tries);
        if (!bonus.isEmpty()) {
            items.addAll(bonus);
            FishingHook.showFlareForBonusDrop(sprite);
            Sample.INSTANCE.play( Assets.Sounds.CHARGEUP );
            sprite.showStatus( CharSprite.POSITIVE, "!!!");
            spend(1f);
        }
        return super.act();
    }
}
