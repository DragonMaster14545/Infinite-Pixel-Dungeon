package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.BagQol;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class WndBagTools extends WndOptions {

	private final Bag bag;
	private final WndBag.ItemSelector selector;
	private final ArrayList<String> ids = new ArrayList<>();

	private static String[] labels( ArrayList<String> ids ) {
		ids.add( "search" );
		ids.add( "filter" );
		ids.add( "sort" );
		ids.add( "auto" );
		ids.add( "lock" );
		ids.add( "upgrade" );
		ids.add( "clear" );
		ids.add( "close" );
		String[] out = new String[ids.size()];
		for (int i = 0; i < out.length; i++) {
			String id = ids.get( i );
			switch (id) {
				case "search":
					out[i] = Messages.get( WndBagTools.class, "opt_search", BagQol.query.isEmpty() ? "-" : BagQol.query );
					break;
				case "filter":
					out[i] = Messages.get( WndBagTools.class, "opt_filter", Messages.get( WndBagTools.class, "filter_" + BagQol.filter ) );
					break;
				case "sort":
					out[i] = Messages.get( WndBagTools.class, "opt_sort" );
					break;
				case "auto":
					out[i] = Messages.get( WndBagTools.class, BagQol.autoSort ? "opt_auto_on" : "opt_auto_off" );
					break;
				default:
					out[i] = Messages.get( WndBagTools.class, "opt_" + id );
					break;
			}
		}
		return out;
	}

	public WndBagTools( Bag bag, WndBag.ItemSelector selector ) {
		this( bag, selector, new ArrayList<String>() );
	}

	private WndBagTools( Bag bag, WndBag.ItemSelector selector, ArrayList<String> ids ) {
		super( null, Messages.get( WndBagTools.class, "title" ), "", labels( ids ) );
		this.bag = bag;
		this.selector = selector;
		this.ids.addAll( ids );
	}

	private void reopen() {
		WndBag.reopen( bag, selector );
	}

	@Override
	protected void onSelect( int index ) {
		if (index < 0 || index >= ids.size()) return;
		switch (ids.get( index )) {
			case "search":
				GameScene.show( new WndTextInput( Messages.get( WndBagTools.class, "search_title" ),
						Messages.get( WndBagTools.class, "search_body" ), BagQol.query, 30, false,
						Messages.get( WndBagTools.class, "ok" ), Messages.get( WndBagTools.class, "cancel" ) ) {
					@Override
					public void onSelect( boolean positive, String text ) {
						if (positive) {
							BagQol.query = text.trim();
							BagQol.setPage( bag, 0 );
							reopen();
						}
					}
				} );
				break;
			case "filter":
				String[] names = new String[BagQol.FILTER_COUNT];
				for (int i = 0; i < names.length; i++) names[i] = Messages.get( WndBagTools.class, "filter_" + i );
				GameScene.show( new WndOptions( null, Messages.get( WndBagTools.class, "filter_title" ), "", names ) {
					@Override
					protected void onSelect( int i ) {
						if (i >= 0) {
							BagQol.filter = i;
							BagQol.setPage( bag, 0 );
							reopen();
						}
					}
				} );
				break;
			case "sort":
				String[] sorts = { Messages.get( WndBagTools.class, "sort_0" ), Messages.get( WndBagTools.class, "sort_1" ),
						Messages.get( WndBagTools.class, "sort_2" ) };
				GameScene.show( new WndOptions( null, Messages.get( WndBagTools.class, "sort_title" ), "", sorts ) {
					@Override
					protected void onSelect( int i ) {
						if (i >= 0) {
							BagQol.sortAll( i );
							GLog.p( Messages.get( WndBagTools.class, "sorted" ) );
							reopen();
						}
					}
				} );
				break;
			case "auto":
				BagQol.autoSort = !BagQol.autoSort;
				if (BagQol.autoSort) BagQol.sortAll( BagQol.sortMode );
				reopen();
				break;
			case "lock":
				GameScene.selectItem( new WndBag.ItemSelector() {
					@Override
					public String textPrompt() {
						return Messages.get( WndBagTools.class, "lock_prompt" );
					}

					@Override
					public boolean itemSelectable( Item item ) {
						return item != null && !(item instanceof Bag);
					}

					@Override
					public void onSelect( Item item ) {
						if (item != null) {
							item.locked = !item.locked;
							GLog.i( Messages.get( WndBagTools.class, item.locked ? "locked" : "unlocked", item.name() ) );
						}
						reopen();
					}
				} );
				break;
			case "upgrade":
				GameScene.show( new WndBagUpgrade( bag, new WndBagUpgrade.BagUpgradeDone() {
					@Override
					public void run() {
						reopen();
					}
				} ) );
				break;
			case "clear":
				BagQol.clearFilters();
				reopen();
				break;
			default:
				break;
		}
	}
}
