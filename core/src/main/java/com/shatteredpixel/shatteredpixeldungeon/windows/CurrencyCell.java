package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.PointerArea;

public class CurrencyCell extends Button {

	private final ColorBlock border;
	private final ColorBlock body;
	private final ColorBlock stripe;
	private final RenderedTextBlock name;
	private final RenderedTextBlock amount;
	private final RenderedTextBlock tag;
	private final Runnable action;

	public CurrencyCell( String label, String amountText, String tagText, int rgb, int bodyColor, Runnable action ) {
		super();
		this.action = action;
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;

		border = new ColorBlock( 1, 1, 0xFF000000 | rgb );
		add( border );
		body = new ColorBlock( 1, 1, bodyColor );
		add( body );
		stripe = new ColorBlock( 1, 1, 0xFF000000 | rgb );
		add( stripe );

		name = CardArt.clamp( label, 5, 30, 1 );
		name.hardlight( rgb );
		add( name );

		amount = CardArt.clamp( amountText, 6, 30, 1 );
		amount.hardlight( 0xFFFFFF );
		add( amount );

		tag = CardArt.clamp( tagText, 4, 30, 1 );
		tag.hardlight( 0x999999 );
		add( tag );
	}

	@Override
	public void onClick() {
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
		stripe.y = y + 1;
		stripe.size( width - 2, 2 );
		name.setPos( x + 2, y + 4 );
		amount.setPos( x + 2, y + 4 + name.height() + 1 );
		tag.setPos( x + 2, y + height - tag.height() - 2 );
	}
}
