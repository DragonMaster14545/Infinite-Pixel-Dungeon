package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Achievements;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ListRefresh;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.AchievementMath;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.math.BigInteger;
import java.util.ArrayList;

public class AchievementsTab extends Component {

	private static final int ROW = 38;
	private static final int HEADER = 12;
	private static final int PAD = 4;

	private RenderedTextBlock rankText;
	private RenderedTextBlock infoText;
	private RenderedTextBlock titleText;
	private ScrollPane pane;
	private Component content;

	private final ArrayList<Float> tops = new ArrayList<>();
	private final ArrayList<Achievements.Def> refs = new ArrayList<>();

	private float listH = 40;
	private boolean dirty = true;
	private float timer = 0f;
	private int lastSig = 0;

	@Override
	protected void createChildren() {
		super.createChildren();
		rankText = PixelScene.renderTextBlock( 8 );
		rankText.hardlight( Window.TITLE_COLOR );
		add( rankText );
		infoText = PixelScene.renderTextBlock( 6 );
		infoText.hardlight( 0xCCCCCC );
		add( infoText );
		titleText = PixelScene.renderTextBlock( 6 );
		add( titleText );
		pane = new ScrollPane( new Component() ) {
			@Override
			public void onClick( float px, float py ) {
				if ( px < 0 || py < 0 ) return;
				for (int i = 0; i < tops.size(); i++) {
					Achievements.Def d = refs.get( i );
					if ( d == null ) continue;
					float top = tops.get( i );
					if ( py >= top && py < top + ROW - 2 ) {
						openTitles( d );
						return;
					}
				}
			}
		};
		add( pane );
		content = pane.content();
	}

	@Override
	protected void layout() {
		super.layout();
		if ( rankText == null || width <= 0 ) return;
		layoutHeader();
		dirty = true;
	}

	private void layoutHeader() {
		rankText.maxWidth( (int) width );
		rankText.setPos( x, y );

		infoText.maxWidth( (int) width );
		infoText.setPos( x, (float) Math.ceil( rankText.bottom() ) + 1 );

		titleText.maxWidth( (int) width );
		titleText.setPos( x, (float) Math.ceil( infoText.bottom() ) + 1 );

		float listTop = (float) Math.ceil( titleText.bottom() ) + 3;
		listH = Math.max( ROW, y + height - listTop );
		pane.setRect( x, listTop, width, listH );
	}

	@Override
	public void update() {
		super.update();
		if ( !visible || !active || content == null || width <= 0 ) return;
		timer -= Game.elapsed;
		if ( !dirty && timer > 0 ) return;
		timer = 0.5f;
		int sig = Achievements.signature();
		if ( !dirty && sig == lastSig ) return;
		lastSig = sig;
		dirty = false;
		build();
	}

	private void build() {
		long rank = Achievements.rank();
		rankText.text( Messages.get( AchievementsTab.class, "rank_line", rank, Achievements.rankName() ) );
		infoText.text( Messages.get( AchievementsTab.class, "levels_line", Achievements.totalLevels(), Achievements.levelsToNextRank() ) );
		String title = Achievements.equippedTitle();
		if ( title == null ) {
			titleText.text( Messages.get( AchievementsTab.class, "title_none" ) );
			titleText.hardlight( 0x999999 );
		} else {
			titleText.text( Messages.get( AchievementsTab.class, "title_line", title ) );
			titleText.hardlight( 0xFFFFFF );
		}

		float keep = content.camera != null ? content.camera.scroll.y : 0;

		layoutHeader();

		ListRefresh.clear( content );
		tops.clear();
		refs.clear();
		float pos = 0;
		for (int g = 0; g < Achievements.GROUPS; g++) {
			RenderedTextBlock head = PixelScene.renderTextBlock( Messages.get( AchievementsTab.class, "group_" + g ), 6 );
			head.hardlight( 0x88AACC );
			head.setPos( 2, pos + 3 );
			content.add( head );
			pos += HEADER;
			for (Achievements.Def d : Achievements.DEFS) {
				if ( d.group != g ) continue;
				addRow( d, pos );
				tops.add( pos );
				refs.add( d );
				pos += ROW;
			}
		}
		content.setSize( width, pos );
		pane.setSize( width, listH );
		pane.scrollTo( 0, keep );
	}

	private void addRow( Achievements.Def d, float top ) {
		int lvl = Achievements.level( d );
		boolean maxed = Achievements.maxed( d );
		int col = AchievementMath.tierColor( lvl );
		int nextCol = AchievementMath.tierColor( lvl + 1 );

		ColorBlock bg = new ColorBlock( width, ROW - 2, 0x99303338 );
		bg.x = 0;
		bg.y = top;
		content.add( bg );

		ColorBlock stripe = new ColorBlock( 3, ROW - 2, 0xFF000000 | col );
		stripe.x = 0;
		stripe.y = top;
		content.add( stripe );

		String label = maxed ? Achievements.titleOf( d, lvl ) : Achievements.name( d ) + " " + AchievementMath.roman( lvl + 1L );
		String badge = maxed ? Messages.get( AchievementsTab.class, "max" ) : Messages.get( AchievementsTab.class, "level_short", lvl );
		RenderedTextBlock badgeText = PixelScene.renderTextBlock( badge, 6 );
		badgeText.hardlight( lvl > 0 ? col : 0x888888 );
		badgeText.setPos( width - badgeText.width() - PAD, top + 3 );
		content.add( badgeText );

		RenderedTextBlock name = PixelScene.renderTextBlock( label, 7 );
		name.maxWidth( (int) ( width - badgeText.width() - PAD * 3 - 4 ) );
		name.hardlight( lvl > 0 ? col : 0xDDDDDD );
		name.setPos( PAD + 3, top + 2 );
		content.add( name );

		BigInteger total = Achievements.total( d );
		BigInteger next = Achievements.nextTarget( d );
		String desc = Messages.get( AchievementsTab.class, "desc_" + d.id, Big.fmt( next ) );
		RenderedTextBlock descText = PixelScene.renderTextBlock( desc, 5 );
		descText.maxWidth( (int) ( width - PAD * 2 - 3 ) );
		descText.hardlight( 0xAAAAAA );
		descText.setPos( PAD + 3, top + 12 );
		content.add( descText );

		String prog = maxed ? Big.fmt( total ) : Messages.get( AchievementsTab.class, "progress", Big.fmt( total ), Big.fmt( next ) );
		RenderedTextBlock progText = PixelScene.renderTextBlock( prog, 5 );
		progText.hardlight( 0xCCCCCC );
		progText.setPos( PAD + 3, top + ROW - 13 );
		content.add( progText );

		float barW = width - PAD * 2 - 3;
		ColorBlock barBg = new ColorBlock( barW, 3, 0xFF202225 );
		barBg.x = PAD + 3;
		barBg.y = top + ROW - 6;
		content.add( barBg );
		float fill = (float) ( barW * Achievements.progress( d ) );
		if ( fill > 0f ) {
			ColorBlock bar = new ColorBlock( fill, 3, 0xFF000000 | ( maxed ? col : nextCol ) );
			bar.x = PAD + 3;
			bar.y = top + ROW - 6;
			content.add( bar );
		}
	}

	private void openTitles( final Achievements.Def d ) {
		final ArrayList<Integer> levels = Achievements.titleLevels( d );
		final boolean canRemove = Achievements.equippedTitle() != null;
		final int offset = canRemove ? 1 : 0;
		String[] labels = new String[levels.size() + offset];
		if ( canRemove ) labels[0] = Messages.get( AchievementsTab.class, "unequip" );
		for (int i = 0; i < levels.size(); i++) {
			labels[i + offset] = Messages.get( AchievementsTab.class, "equip_option", Achievements.titleOf( d, levels.get( i ) ) );
		}

		String body = Messages.get( AchievementsTab.class, "desc_" + d.id, Big.fmt( Achievements.nextTarget( d ) ) )
				+ "\n\n" + Messages.get( AchievementsTab.class, "detail", Big.fmt( Achievements.total( d ) ), Achievements.level( d ) );
		if ( levels.isEmpty() ) body += "\n" + Messages.get( AchievementsTab.class, "detail_locked" );

		WndPagedChoice w = new WndPagedChoice( Achievements.name( d ), body, labels, new WndPagedChoice.Callback() {
			@Override
			public void onChoose( int index ) {
				if ( canRemove && index == 0 ) {
					Achievements.unequip();
				} else if ( index - offset >= 0 && index - offset < levels.size() ) {
					Achievements.equip( d.id, levels.get( index - offset ) );
				}
				AchievementsTab.this.dirty = true;
			}
		} );
		if ( ShatteredPixelDungeon.scene() instanceof GameScene ) {
			GameScene.show( w );
		} else {
			ShatteredPixelDungeon.scene().addToFront( w );
		}
	}
}