package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.cards.Card;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;

public class CardTile extends Button {

	public static final int W = 36;
	public static final int BAND = 10;

	private final ColorBlock border;
	private final ColorBlock body;
	private final ColorBlock band;
	private final ColorBlock gem;
	private final Image art;
	private final RenderedTextBlock cost;
	private final RenderedTextBlock name;
	private final RenderedTextBlock left;
	private final RenderedTextBlock right;

	public CardTile( Card c, String costText, boolean enabled, boolean selected, String leftText, String rightText ) {
		super();
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;

		border = new ColorBlock( 1, 1, selected ? 0xFFFFDD44 : 0xFF15171A );
		add( border );
		body = new ColorBlock( 1, 1, bodyColor( c ) );
		add( body );
		band = new ColorBlock( 1, 1, bandColor( c ) );
		add( band );
		gem = new ColorBlock( 1, 1, 0xFF000000 | c.rarityColor() );
		add( gem );

		art = CardArt.card( c );
		add( art );

		cost = PixelScene.renderTextBlock( costText, 7 );
		cost.hardlight( enabled ? 0xFFEE88 : 0xFF6666 );
		add( cost );

		name = CardArt.clamp( c.name(), 5, W - 4, 2 );
		name.hardlight( c.rarityColor() );
		name.align( RenderedTextBlock.CENTER_ALIGN );
		add( name );

		left = PixelScene.renderTextBlock( leftText == null ? "" : leftText, 5 );
		left.hardlight( 0xFFA377 );
		add( left );
		right = PixelScene.renderTextBlock( rightText == null ? "" : rightText, 5 );
		right.hardlight( 0x77B5FF );
		add( right );

		if ( !enabled ) {
			art.alpha( 0.45f );
			name.alpha( 0.55f );
			left.alpha( 0.55f );
			right.alpha( 0.55f );
		}
	}

	private static int bodyColor( Card c ) {
		switch ( c.kind ) {
			case ATTACK: return 0xFF3B2424;
			case POWER: return 0xFF31243F;
			case CURSE: return 0xFF262626;
			default: return 0xFF222F3D;
		}
	}

	private static int bandColor( Card c ) {
		switch ( c.kind ) {
			case ATTACK: return 0xFF7A3A33;
			case POWER: return 0xFF62408A;
			case CURSE: return 0xFF4A4A4A;
			default: return 0xFF3A6385;
		}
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
		band.x = x + 1;
		band.y = y + 1;
		band.size( width - 2, BAND );
		gem.x = x + width - 6;
		gem.y = y + 4;
		gem.size( 3, 3 );
		cost.setPos( x + 3, y + 1 + ( BAND - cost.height() ) / 2f );
		CardArt.place( art, x + ( width - 16 ) / 2f, y + BAND + 1, 16 );
		name.setPos( x + ( width - name.width() ) / 2f, y + BAND + 19 );
		left.setPos( x + 3, y + height - left.height() - 2 );
		right.setPos( x + width - right.width() - 3, y + height - right.height() - 2 );
	}
}
