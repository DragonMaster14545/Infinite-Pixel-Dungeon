package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.cards.Card;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

public class CardCell extends Button {

	private final ColorBlock border;
	private final ColorBlock body;
	private final ColorBlock stripe;
	private final Image art;
	private final RenderedTextBlock cost;
	private final RenderedTextBlock level;
	private final RenderedTextBlock owned;
	private final RenderedTextBlock inDeck;
	private final RenderedTextBlock name;
	private final Runnable action;

	public CardCell( Card c, boolean usable, int ownedCount, int deckCount, Runnable action ) {
		super();
		this.action = action;
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;

		border = new ColorBlock( 1, 1, 0xFF000000 | c.rarityColor() );
		border.alpha( 0.80f );
		add( border );
		body = new ColorBlock( 1, 1, bodyColor( c ) );
		add( body );
		stripe = new ColorBlock( 1, 1, 0xFF000000 | c.rarityColor() );
		add( stripe );

		art = CardArt.card( c );
		add( art );

		cost = PixelScene.renderTextBlock( c.costText(), 6 );
		cost.hardlight( usable ? 0xFFEE88 : 0xFF6666 );
		add( cost );

		level = PixelScene.renderTextBlock( c.level > 0 ? Card.suffix( c.level ) : ( c.fused() ? "F" : ( c.custom() ? "C" : "" ) ), 6 );
		level.hardlight( c.level > 0 ? 0x88FF88 : 0xFFAA55 );
		add( level );

		owned = PixelScene.renderTextBlock( "x" + ownedCount, 5 );
		owned.hardlight( 0xDDDDDD );
		add( owned );

		inDeck = PixelScene.renderTextBlock( deckCount > 0 ? String.valueOf( deckCount ) : "", 5 );
		inDeck.hardlight( 0x77B5FF );
		add( inDeck );

		name = CardArt.clamp( c.name(), 5, 34, 1 );
		name.hardlight( usable ? c.rarityColor() : 0x808080 );
		add( name );

		if ( !usable ) art.alpha( 0.45f );
	}

	private static int bodyColor( Card c ) {
		switch ( c.kind ) {
			case ATTACK: return 0xFF3B2424;
			case POWER: return 0xFF31243F;
			case CURSE: return 0xFF262626;
			default: return 0xFF222F3D;
		}
	}

	private boolean coveredByWindow() {
		if ( Game.scene() == null ) return false;

		Window mine = null;
		for (Gizmo g = this; g != null; g = g.parent) {
			if ( g instanceof Window ) {
				mine = (Window) g;
				break;
			}
		}

		boolean after = mine == null;
		for (Gizmo g : Game.scene().members.toArray( new Gizmo[0] )) {
			if ( g == mine ) {
				after = true;
				continue;
			}
			if ( after && g instanceof Window && g.visible && g.active
					&& !( (Window) g ).isDestroyed() && ( (Window) g ).blocksInput() ) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void onClick() {
		if ( coveredByWindow() ) return;
		if ( action != null ) action.run();
	}

	@Override
	protected void layout() {
		super.layout();
		border.x = x;
		border.y = y;
		border.size( width, height );
		body.x = x + 1;
		body.y = y + 1;
		body.size( width - 2, height - 2 );
		stripe.x = x + 1;
		stripe.y = y + height - 3;
		stripe.size( width - 2, 2 );
		cost.setPos( x + 3, y + 3 );
		level.setPos( x + width - level.width() - 3, y + 3 );
		float box = Math.max( 8, Math.min( width - 6, height - 18 ) );
		CardArt.place( art, x + ( width - box ) / 2f, y + 7, box );
		owned.setPos( x + width - owned.width() - 2, y + 7 + box - owned.height() );
		inDeck.setPos( x + 2, y + 7 + box - inDeck.height() );
		name.setPos( x + ( width - name.width() ) / 2f, y + height - 4 - name.height() );
	}
}