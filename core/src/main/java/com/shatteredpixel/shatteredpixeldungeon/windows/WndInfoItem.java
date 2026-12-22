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

package com.shatteredpixel.shatteredpixeldungeon.windows;


import java.math.BigInteger;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RarityAscension;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BattlePassUI;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndInfoItem extends Window {
	
	private static final float GAP	= 2;

	private static final float MIN_DESC_HEIGHT = 48;
	private static final float BUTTON_RESERVE = 58;

	private static final int WIDTH_MIN = 120;
	private static final int WIDTH_MAX = 350;

	//only one WndInfoItem can appear at a time
	private static WndInfoItem INSTANCE;

	private ScrollPane pane;
	private float paneTop, paneHeight;
	private int paneWidth;

	public WndInfoItem( Heap heap ) {

		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		if (heap.type == Heap.Type.HEAP) {
			fillFields( heap.peek() );

		} else {
			fillFields( heap );

		}
	}
	
	public WndInfoItem( Item item ) {
		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		fillFields( item );
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}

	private void fillFields(Heap heap ) {
		
		IconTitle titlebar = new IconTitle( heap );
		titlebar.color( TITLE_COLOR );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock( heap.info(), 6 );

		layoutFields(titlebar, txtInfo, null);
	}
	
	private void fillFields( Item item ) {
		
		int color = TITLE_COLOR;
		if (item.levelKnown && (item.level().compareTo(BigInteger.ZERO) > 0)) {
			color = ItemSlot.UPGRADED;
		} else if (item.levelKnown && (item.level().compareTo(BigInteger.ZERO) < 0)) {
			color = ItemSlot.DEGRADED;
		} else if (!item.customName.isEmpty()) {
			color = BLUE;
		}

		IconTitle titlebar = getIconTitle(item);
		titlebar.color( color );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock( item.info(), 6 );
		
		layoutFields(titlebar, txtInfo, item);
	}

	protected IconTitle getIconTitle(Item item) {
		return new IconTitle(item);
	}
	private void layoutFields(IconTitle title, RenderedTextBlock info, Item item){
		int width = WIDTH_MIN;
		boolean bar = item != null && item.levelRarity;
		float barH = bar ? 14 + GAP : 0;

		info.maxWidth(width);

		//window can go out of the screen on landscape, so widen it as appropriate
		while (PixelScene.landscape()
				&& info.height() > 100
				&& width < WIDTH_MAX){
			width += 20;
			info.maxWidth(width);
		}

		title.setRect( 0, 0, width, 0 );
		add( title );

		float top = (float)Math.ceil( title.bottom() ) + GAP;
		float maxHeight = Math.max(MIN_DESC_HEIGHT,
				PixelScene.uiCamera.height - chrome.marginVer() - top - BUTTON_RESERVE);

		boolean scrolls = info.height() + barH > maxHeight;
		float bottom;
		if (scrolls) {
			info.maxWidth( width - 3 );
			paneTop = top;
			paneWidth = width;
			paneHeight = (float)Math.floor( maxHeight );
			bottom = top + paneHeight + 2;
		} else {
			info.setPos( title.left(), top );
			PixelScene.align( info );
			add( info );
			bottom = (float)Math.ceil( info.bottom() ) + 2;
		}

		float barTop = bottom;
		if (bar && !scrolls) bottom += barH;

		resize( width, (int)Math.ceil( bottom ) );

		if (scrolls) {
			Component content = new Component();
			content.add( info );
			info.setPos( 0, 0 );
			float contentH = info.height();

			if (bar) {
				BattlePassUI.Bar b = new BattlePassUI.Bar();
				content.add( b );
				b.setRect( 0, (float)Math.ceil( info.height() ) + GAP, width - 3, 14 );
				b.set( RarityAscension.barFraction( item ), RarityAscension.barText( item ), RarityAscension.barColor( item ) );
				contentH = b.bottom();
			}
			content.setSize( width, contentH );

			pane = new ScrollPane( content );
			add( pane );
			pane.setRect( 0, paneTop, paneWidth, paneHeight );
		} else if (bar) {
			BattlePassUI.Bar b = new BattlePassUI.Bar();
			add( b );
			b.setRect( 0, barTop, width, 14 );
			b.set( RarityAscension.barFraction( item ), RarityAscension.barText( item ), RarityAscension.barColor( item ) );
		}
	}

	@Override
	public void resize( int w, int h ) {
		super.resize( w, h );
		relayoutPane();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		relayoutPane();
	}

	private void relayoutPane() {
		if (pane != null) pane.setRect( 0, paneTop, paneWidth, paneHeight );
	}
}
