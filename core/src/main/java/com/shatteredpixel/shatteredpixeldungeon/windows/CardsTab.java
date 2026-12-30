package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.cards.CardCollection;
import com.shatteredpixel.shatteredpixeldungeon.cards.DuelRewards;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.ui.Component;

public class CardsTab extends Component {

	private RenderedTextBlock text;
	private RedButton open;

	@Override
	protected void createChildren() {
		super.createChildren();
		text = PixelScene.renderTextBlock( "", 6 );
		add( text );
		open = new RedButton( Messages.get( WndDuel.class, "open_hall" ), 8 ) {
			@Override
			public void onClick() {
				GameScene.show( new WndCards() );
			}
		};
		add( open );
	}

	@Override
	protected void layout() {
		super.layout();
		CardCollection cc = CardCollection.INSTANCE;
		text.text( Messages.get( WndDuel.class, "tab_summary", cc.deckSize(), CardCollection.MAX_DECK, cc.active + 1, cc.wins, cc.ownedKinds(), cc.dust, DuelRewards.paidLeft(), DuelRewards.PAID_PER_FLOOR ) );
		text.maxWidth( (int) width );
		text.setPos( x, y + 2 );
		open.setRect( x, text.bottom() + 6, width, 18 );
	}
}
