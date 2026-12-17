package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeEnhance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

public class WndWeaponEnhance extends Window {

	private static final int ROW_H = 30;
	private static final int GAP = 2;
	private static final int BTN_H = 16;

	private final Class<?> cls;
	private final int width;
	private final float listH;
	private final RenderedTextBlock head;
	private final ScrollPane pane;
	private final Component content;

	public WndWeaponEnhance( final Class<?> cls ) {
		super();
		this.cls = cls;

		width = Math.min( 170, (int) PixelScene.uiCamera.width - chrome.marginHor() - 6 );
		int height = (int) PixelScene.uiCamera.height - chrome.marginVer() - 6;

		head = PixelScene.renderTextBlock( 7 );
		head.maxWidth( width );
		add( head );
		float y = 20;

		float listY = y;
		listH = Math.max( 3 * ROW_H, height - y - BTN_H - GAP );
		resize( width, (int) Math.ceil( listY + listH + GAP + BTN_H ) );
		head.setPos( 0, 0 );

		pane = new ScrollPane( new Component() ) {
			@Override
			public void onClick( float x, float yy ) {
				if (x < 0 || x > width || yy < 0) return;
				int idx = (int) (yy / ROW_H);
				if (idx < 0 || idx >= TypeEnhance.IDS.length) return;
				int res = TypeEnhance.buy( cls, idx );
				if (res == TypeEnhance.OK) {
					GLog.p( Messages.get( WndWeaponEnhance.class, "bought", Messages.get( TypeEnhance.class, "name_" + TypeEnhance.IDS[idx] ) ) );
				} else {
					GLog.w( Messages.get( WndWeaponEnhance.class, "fail_" + res ) );
				}
				build();
			}
		};
		add( pane );
		pane.setRect( 0, listY, width, listH );
		content = pane.content();

		RedButton back = new RedButton( Messages.get( this, "back" ) ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		back.setRect( 0, listY + listH + GAP, width, BTN_H );
		add( back );

		TypeMastery.define( cls );
		build();
	}

	private void build() {
		ListRefresh.defer( this, new Runnable() {
			@Override
			public void run() {
				rebuild();
			}
		} );
	}

	private void rebuild() {
		if (isDestroyed()) return;
		String id = TypeMastery.currencyId( cls );
		head.text( Messages.get( this, "head", TypeMastery.weaponName( cls ), Currencies.fmt( id, Currencies.get( id ) ) ) );
		float scrollY = content.camera != null ? content.camera.scroll.y : 0;
		ListRefresh.clear( content );
		String col = String.format( "%06X", Currencies.color( id ) & 0xFFFFFF );
		for (int i = 0; i < TypeEnhance.IDS.length; i++) {
			String key = TypeEnhance.IDS[i];
			boolean maxed = TypeEnhance.maxed( cls, i );
			boolean can = !maxed && Currencies.canAfford( id, TypeEnhance.cost( cls, i ) );
			ColorBlock row = new ColorBlock( width, ROW_H - 1, can ? 0x99524A1A : 0x9953564D );
			row.y = i * ROW_H;
			content.add( row );
			int lv = TypeEnhance.level( cls, i );
			String lvText = TypeEnhance.MAX[i] > 0 ? lv + "/" + TypeEnhance.MAX[i] : String.valueOf( lv );
			RenderedTextBlock t1 = PixelScene.renderTextBlock( Messages.get( TypeEnhance.class, "name_" + key ) + "  " + lvText, 7 );
			t1.maxWidth( width - 4 );
			t1.setPos( 3, i * ROW_H + 2 );
			content.add( t1 );
			RenderedTextBlock t2 = PixelScene.renderTextBlock( Messages.get( TypeEnhance.class, "desc_" + key ), 5 );
			t2.hardlight( 0xBBBBBB );
			t2.maxWidth( width - 4 );
			t2.setPos( 3, i * ROW_H + 11 );
			content.add( t2 );
			String cost = maxed ? Messages.get( this, "max" )
					: "[#" + col + "]" + Messages.get( this, "cost", TypeEnhance.cost( cls, i ) ) + "[]";
			RenderedTextBlock t3 = PixelScene.renderTextBlock( cost, 6 );
			t3.setPos( 3, i * ROW_H + 20 );
			content.add( t3 );
		}
		content.setSize( width, TypeEnhance.IDS.length * ROW_H );
		pane.setSize( width, listH );
		pane.scrollTo( 0, scrollY );
	}
}
