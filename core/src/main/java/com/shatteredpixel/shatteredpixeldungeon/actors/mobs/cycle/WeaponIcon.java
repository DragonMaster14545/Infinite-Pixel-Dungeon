package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.cycle;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class WeaponIcon extends ItemSprite {

	public static final float SCALE = 0.5f;

	private final Mob mob;
	private boolean muted = false;

	public WeaponIcon( Mob mob, Item weapon ) {
		super( weapon );
		this.mob = mob;
		scale.set( SCALE );
	}

	public void setMuted( boolean muted ) {
		this.muted = muted;
	}

	@Override
	public void update() {
		super.update();
		if (mob == null || !mob.isAlive() || mob.sprite == null || mob.sprite.parent == null) {
			killAndErase();
			return;
		}
		visible = mob.sprite.visible;
		alpha( muted ? 0.3f : 1f );
		x = mob.sprite.x + mob.sprite.width() - ItemSprite.SIZE * SCALE;
		y = mob.sprite.y + mob.sprite.height() - ItemSprite.SIZE * SCALE;
	}
}
