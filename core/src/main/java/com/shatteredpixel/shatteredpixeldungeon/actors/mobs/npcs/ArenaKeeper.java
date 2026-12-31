package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

public class ArenaKeeper extends Shopkeeper {

    @Override
    public CharSprite sprite() {
        CharSprite s = super.sprite();
        s.tint( 0xC8A040, 0.3f );
        return s;
    }

    @Override
    public void damage( BigInteger dmg, Object src ) {
    }

    @Override
    public boolean add( Buff buff ) {
        return false;
    }

    @Override
    public void flee() {
    }
}
