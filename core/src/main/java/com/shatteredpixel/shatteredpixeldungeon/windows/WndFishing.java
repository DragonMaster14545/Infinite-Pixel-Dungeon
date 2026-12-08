package com.shatteredpixel.shatteredpixeldungeon.windows;

import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Hook;
import com.shatteredpixel.shatteredpixeldungeon.items.fishingrods.FishingRod;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

public class WndFishing extends Window {

	private static final int WIDTH = 120;
	private static final int GAP = 2;
	private static final int BTN_H = 14;
	private static final int HOOK_W = 20;
	private static final int HOOKS_PER_ROW = 5;
	private static final int TITLE_H = 12;
	private static final int TOOLBAR = 28;
	private static final int SCREEN_MARGIN = 3;
	private static final int MAX_HOOK_ROWS = 3;
	private static final int ARROW_W = 18;

	private static WndFishing INSTANCE = null;
	private static int selected = 0;

	private ScrollPane pane;
	private int paneY;
	private int viewH;

	public static void open() {
		GameScene.cancel();
		open( 0 );
	}

	private static void open( float scroll ) {
		if (Game.scene() == null) return;
		if (INSTANCE != null) INSTANCE.hide();
		Game.scene().addToFront( new WndFishing( scroll ) );
	}

	private WndFishing( float scroll ) {
		super( 0, 0, Chrome.get( Chrome.Type.TOAST_TR ) );
		INSTANCE = this;

		shadow.am = 0f;
		shadow.visible = false;

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.titleCase( Messages.get( this, "title" ) ), 8 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (int) ((WIDTH - title.width()) / 2f), 1 );
		PixelScene.align( title );
		add( title );

		final Hero hero = Dungeon.hero;
		final ArrayList<FishingRod> rods = FishingRod.rods( hero );
		if (selected >= rods.size()) selected = rods.size() - 1;
		if (selected < 0) selected = 0;

		int y = TITLE_H;
		int hookBottom;

		if (rods.isEmpty()) {
			RenderedTextBlock none = PixelScene.renderTextBlock( Messages.get( this, "none" ), 6 );
			none.maxWidth( WIDTH );
			none.setPos( 0, y );
			add( none );
			y = (int) Math.ceil( none.bottom() ) + GAP;
			paneY = y;
			viewH = 0;
			hookBottom = y;
		} else {
			final FishingRod rod = rods.get( selected );

			RedButton prev = new RedButton( "<", 7 ) {
				@Override
				public void onClick() {
					selected = (selected + rods.size() - 1) % rods.size();
					refresh();
				}
			};
			prev.enable( rods.size() > 1 );
			prev.setRect( 0, y, ARROW_W, BTN_H );
			add( prev );

			RedButton next = new RedButton( ">", 7 ) {
				@Override
				public void onClick() {
					selected = (selected + 1) % rods.size();
					refresh();
				}
			};
			next.enable( rods.size() > 1 );
			next.setRect( WIDTH - ARROW_W, y, ARROW_W, BTN_H );
			add( next );

			RenderedTextBlock name = PixelScene.renderTextBlock(
					Messages.get( this, "pick", rod.name(), selected + 1, rods.size() ), 6 );
			name.maxWidth( WIDTH - ARROW_W * 2 - GAP * 2 );
			name.setPos( ARROW_W + GAP + (int) ((WIDTH - ARROW_W * 2 - GAP * 2 - name.width()) / 2f),
					y + (BTN_H - name.height()) / 2f );
			PixelScene.align( name );
			add( name );
			y += BTN_H + GAP;

			RenderedTextBlock info = PixelScene.renderTextBlock(
					Messages.get( this, "rod", rod.name(), rod.castCount(), rod.maxCasts() ), 6 );
			info.maxWidth( WIDTH );
			info.setPos( 0, y );
			PixelScene.align( info );
			add( info );
			y = (int) Math.ceil( info.bottom() ) + GAP;

			final int third = (WIDTH - GAP * 2) / 3;
			final int x1 = third + GAP;
			final int x2 = (third + GAP) * 2;

			RedButton cast = new RedButton( Messages.get( this, "cast" ), 6 ) {
				@Override
				public void onClick() {
					hide();
					rod.castFromWindow();
				}
			};
			cast.enable( rod.canCast() );
			cast.setRect( 0, y, third, BTN_H );
			add( cast );

			RedButton bites = new RedButton( Messages.get( this, "bites" ), 6 ) {
				@Override
				public void onClick() {
					rod.reelBites( hero );
					refresh();
				}
			};
			bites.enable( hasBite( rod ) );
			bites.setRect( x1, y, third, BTN_H );
			add( bites );

			RedButton all = new RedButton( Messages.get( this, "reel_all" ), 6 ) {
				@Override
				public void onClick() {
					rod.reelAll( hero );
					refresh();
				}
			};
			all.enable( rod.castCount() > 0 );
			all.setRect( x2, y, WIDTH - x2, BTN_H );
			add( all );
			y += BTN_H + GAP;

			pane = new ScrollPane( new Component() );
			add( pane );
			Component content = pane.content();
			final int hookSpacing = (WIDTH - HOOK_W * HOOKS_PER_ROW) / (HOOKS_PER_ROW - 1);
			ArrayList<Hook> hooks = rod.ownHooks();
			for (int i = 0; i < hooks.size(); i++) {
				final Hook h = hooks.get( i );
				boolean bite = !h.items.isEmpty();
				RedButton hb = new RedButton( bite ? (i + 1) + "!" : Integer.toString( i + 1 ), 6 ) {
					@Override
					public void onClick() {
						rod.reel( h, hero );
						refresh();
					}
				};
				if (bite) hb.textColor( 0xFFFF44 );
				hb.setRect( (i % HOOKS_PER_ROW) * (HOOK_W + hookSpacing),
						(i / HOOKS_PER_ROW) * (BTN_H + GAP), HOOK_W, BTN_H );
				content.add( hb );
			}
			int rows = (hooks.size() + HOOKS_PER_ROW - 1) / HOOKS_PER_ROW;
			int fullH = rows * (BTN_H + GAP);
			content.setSize( WIDTH, fullH );

			int footer = GAP + BTN_H + 2;
			int maxH = (int) PixelScene.uiCamera.height - TOOLBAR - SCREEN_MARGIN - chrome.marginVer() - y - footer;
			viewH = Math.max( 0, Math.min( Math.min( fullH, MAX_HOOK_ROWS * (BTN_H + GAP) ), maxH ) );
			paneY = y;
			hookBottom = y + viewH;
			if (viewH == 0) pane.visible = false;
		}

		int bottom = hookBottom + GAP;
		int half = (WIDTH - GAP) / 2;

		RedButton reelEverything = new RedButton( Messages.get( this, "reel_everything" ), 6 ) {
			@Override
			public void onClick() {
				for (FishingRod r : FishingRod.rods( hero )) r.reelAll( hero );
				refresh();
			}
		};
		reelEverything.setRect( 0, bottom, half, BTN_H + 2 );
		add( reelEverything );

		RedButton close = new RedButton( Messages.get( this, "close" ), 6 ) {
			@Override
			public void onClick() {
				hide();
			}
		};
		close.setRect( half + GAP, bottom, WIDTH - half - GAP, BTN_H + 2 );
		add( close );

		resize( WIDTH, bottom + BTN_H + 2 );

		float uiH = PixelScene.uiCamera.height;
		offset( 0, Math.round( uiH / 2f - TOOLBAR - (height + chrome.marginVer()) / 2f ) );
		boundOffsetWithMargin( SCREEN_MARGIN );
		fitBlocker();

		if (pane != null) {
			pane.setRect( 0, paneY, WIDTH, viewH );
			if (scroll > 0) pane.scrollTo( 0, scroll );
		}
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		fitBlocker();
		if (pane != null) pane.setRect( 0, paneY, WIDTH, viewH );
	}

	private void fitBlocker() {
		if (blocker == null || camera == null) return;
		blocker.x = camera.x / camera.zoom;
		blocker.y = camera.y / camera.zoom;
		blocker.width = chrome.width();
		blocker.height = chrome.height();
	}

	@Override
	public boolean blocksInput() {
		return false;
	}

	private static boolean hasBite( FishingRod rod ) {
		for (Hook h : rod.ownHooks()) if (!h.items.isEmpty()) return true;
		return false;
	}

	private void refresh() {
		if (isDestroyed()) return;
		float scroll = pane != null && pane.content().camera != null ? pane.content().camera.scroll.y : 0;
		hide();
		open( scroll );
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this) INSTANCE = null;
	}

	@Override
	public void onBackPressed() {
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.BACK) {
			hide();
			return true;
		}
		return false;
	}

	private float pollTimer = 0f;
	private String lastState = null;

	@Override
	public void update() {
		super.update();
		if (isDestroyed()) return;
		pollTimer += Game.elapsed;
		if (pollTimer < 0.5f) return;
		pollTimer = 0f;

		StringBuilder sb = new StringBuilder();
		for (FishingRod r : FishingRod.rods( Dungeon.hero )) {
			sb.append( r.castCount() ).append( hasBite( r ) ? '!' : '.' ).append( ',' );
		}
		String state = sb.toString();
		if (lastState == null) {
			lastState = state;
		} else if (!state.equals( lastState )) {
			refresh();
		}
	}
}