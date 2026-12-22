package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.currency.Currencies;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.typemastery.TypeMastery;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BattlePassUI;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.math.BigInteger;

public class WndWeaponMastery extends Window {

	private static final int ROW_H = 22;
	private static final int GAP = 2;
	private static final int BTN_H = 16;

	private final Class<?> cls;
	private final int width;
	private final float listH;
	private final BattlePassUI.Bar bar;
	private final RenderedTextBlock head;
	private final RenderedTextBlock stageText;
	private final ScrollPane pane;
	private final Component content;
	private boolean scrollTop = true;
	private int page;
	private RedButton prevBtn;
	private RedButton nextBtn;

	public WndWeaponMastery( final Class<?> cls ) {
		super();
		this.cls = cls;

		width = Math.min( 170, (int) PixelScene.uiCamera.width - chrome.marginHor() - 6 );
		int height = (int) PixelScene.uiCamera.height - chrome.marginVer() - 6;

		float y = 0;
		head = PixelScene.renderTextBlock( 9 );
		head.hardlight( TITLE_COLOR );
		head.maxWidth( width );
		add( head );
		y += 13;

		stageText = PixelScene.renderTextBlock( 6 );
		stageText.maxWidth( width );
		add( stageText );
		y += 18;

		bar = new BattlePassUI.Bar();
		add( bar );
		float barY = y;
		y += 14 + GAP;

		float listY = y;
		listH = Math.max( 3 * ROW_H, height - y - 2 * (BTN_H + GAP) );
		resize( width, (int) Math.ceil( listY + listH + 2 * (BTN_H + GAP) ) );

		bar.setRect( 0, barY, width, 14 );
		head.setPos( 0, 0 );
		stageText.setPos( 0, 13 );
		page = (TypeMastery.level( cls ) - 1) / TypeMastery.STAGE_LEVELS;

		pane = new ScrollPane( new Component() ) {
			@Override
			public void onClick( float x, float yy ) {
				if (x < 0 || x > width || yy < 0) return;
				int row = (int) (yy / ROW_H);
				int level = page * TypeMastery.STAGE_LEVELS + row + 1;
				if (row >= 0 && row < TypeMastery.STAGE_LEVELS && TypeMastery.claim( cls, level )) {
					GLog.p( Messages.get( WndWeaponMastery.class, "claimed", Messages.get( TypeMastery.class, "amount",
							TypeMastery.reward( cls, level ), Currencies.displayName( TypeMastery.currencyId( cls ) ) ) ) );
					build();
				}
			}
		};
		add( pane );
		pane.setRect( 0, listY, width, listH );
		content = pane.content();

		float by = listY + listH + GAP;
		float third = (width - 2 * GAP) / 3f;
		prevBtn = new RedButton( "<", 7 ) {
			@Override
			public void onClick() {
				if (page > 0) {
					page--;
					scrollTop = true;
					build();
				}
			}
		};
		prevBtn.setRect( 0, by, third, BTN_H );
		add( prevBtn );
		RedButton back = new RedButton( Messages.get( this, "back" ), 7 ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		back.setRect( third + GAP, by, third, BTN_H );
		add( back );
		nextBtn = new RedButton( ">", 7 ) {
			@Override
			public void onClick() {
				if (page < maxPage()) {
					page++;
					scrollTop = true;
					build();
				}
			}
		};
		nextBtn.setRect( (third + GAP) * 2, by, third, BTN_H );
		add( nextBtn );

		RedButton enhance = new RedButton( Messages.get( this, "enhance" ), 7 ) {
			@Override
			public void onClick() {
				if (TypeMastery.category( cls ) == TypeMastery.Cat.WEAPON) GameScene.show( new WndWeaponEnhance( cls ) );
				else GameScene.show( new WndGearEnhance( cls ) );
			}
		};
		enhance.enable( Dungeon.hero != null );
		enhance.setRect( 0, by + BTN_H + GAP, width, BTN_H );
		add( enhance );

		TypeMastery.define( cls );
		build();
	}

	private int maxPage() {
		return Math.max( TypeMastery.STAGES - 1, (TypeMastery.level( cls ) - 1) / TypeMastery.STAGE_LEVELS + 5 );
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
		int level = TypeMastery.level( cls );
		int stage = TypeMastery.stage( level );
		BigInteger into = TypeMastery.into( cls );
		BigInteger need = TypeMastery.need( level );
		String id = TypeMastery.currencyId( cls );

		head.text( TypeMastery.weaponName( cls ) );
		bar.set( BattlePassUI.frac( into, need ), Messages.get( this, "bar", level, into, need ), TypeMastery.STAGE_COLORS[stage] );

		int first = page * TypeMastery.STAGE_LEVELS + 1;
		int last = first + TypeMastery.STAGE_LEVELS - 1;
		stageText.text( Messages.get( this, "stage", stage + 1, TypeMastery.STAGES, level,
				Currencies.fmt( id, Currencies.get( id ) ) ) + "\n" + Messages.get( this, "page", page + 1, first, last ) );
		prevBtn.enable( page > 0 );
		nextBtn.enable( page < maxPage() );

		float scrollY = scrollTop || content.camera == null ? 0 : content.camera.scroll.y;
		scrollTop = false;
		ListRefresh.clear( content );
		for (int l = first; l <= last; l++) {
			int i = l - first;
			int st = TypeMastery.stage( l );
			boolean claimed = TypeMastery.claimed( cls, l );
			boolean can = TypeMastery.claimable( cls, l );
			int bg = claimed ? 0x99203820 : can ? 0x99524A1A : 0x9953564D;
			ColorBlock row = new ColorBlock( width, ROW_H - 1, bg );
			row.x = 0;
			row.y = i * ROW_H;
			content.add( row );
			ColorBlock tag = new ColorBlock( 3, ROW_H - 1, 0xFF000000 | TypeMastery.STAGE_COLORS[st] );
			tag.x = 0;
			tag.y = i * ROW_H;
			content.add( tag );
			RenderedTextBlock t1 = PixelScene.renderTextBlock( Messages.get( this, "row_level", l, st + 1 ), 7 );
			t1.setPos( 6, i * ROW_H + 2 );
			content.add( t1 );
			String col = String.format( "%06X", Currencies.color( id ) & 0xFFFFFF );
			RenderedTextBlock t2 = PixelScene.renderTextBlock( "[#" + col + "]" + Messages.get( TypeMastery.class, "amount",
					TypeMastery.reward( cls, l ), Currencies.displayName( id ) ) + "[]", 6 );
			t2.maxWidth( width - 6 - 44 );
			t2.setPos( 6, i * ROW_H + 11 );
			content.add( t2 );
			String status = claimed ? Messages.get( this, "claimed_tag" ) : can ? Messages.get( this, "claim_tag" ) : Messages.get( this, "locked_tag" );
			RenderedTextBlock t3 = PixelScene.renderTextBlock( status, 6 );
			t3.hardlight( claimed ? 0x88CC88 : can ? 0xFFD700 : 0x808080 );
			t3.setPos( width - t3.width() - 3, i * ROW_H + (ROW_H - t3.height()) / 2f );
			content.add( t3 );
		}
		content.setSize( width, TypeMastery.STAGE_LEVELS * ROW_H );
		pane.setSize( width, listH );
		pane.scrollTo( 0, scrollY );
	}
}
