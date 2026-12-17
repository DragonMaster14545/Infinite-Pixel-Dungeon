/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

public class WndJournalItem extends WndTitledMessage {

	public WndJournalItem(Image icon, String title, String message ) {
		this( icon, title, message, null );
	}

	public WndJournalItem(Image icon, String title, String message, Class<?> itemClass ) {
		super( icon, title, message);

		PointerArea blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				onBackPressed();
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add(blocker);

		if (itemClass != null && !"???".equals( title ) && TypeMastery.isMastered( itemClass )) {
			float by = text.bottom() + 4;
			final Class<?> cls = itemClass;
			RedButton btn = new RedButton( Messages.get( WndJournalItem.class, "mastery" ) ) {
				@Override
				public void onClick() {
					ShatteredPixelDungeon.scene().addToFront( new WndWeaponMastery( cls ) );
				}
			};
			btn.setRect( 0, by, width, 16 );
			add( btn );
			resize( (int) width, (int) (by + 16 + 2) );
			btn.setRect( 0, by, width, 16 );
		}

	}

}
