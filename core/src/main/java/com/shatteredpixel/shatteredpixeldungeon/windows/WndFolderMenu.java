package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import java.util.ArrayList;

public class WndFolderMenu extends WndOptions {

	private final Folders.Host host;
	private final String cur;
	private final Callback done;
	private final ArrayList<String> ids = new ArrayList<>();

	public interface Callback {
		void onDone( String newCurrent );
	}

	private static String[] labels( Folders.Host host, String cur, ArrayList<String> ids ) {
		ids.add( "new" );
		if (!cur.isEmpty() && !host.lockedFolder( cur )) {
			ids.add( "rename" );
			ids.add( "move" );
			ids.add( "delete" );
		}
		ids.add( "cancel" );
		String[] out = new String[ids.size()];
		for (int i = 0; i < out.length; i++) out[i] = Messages.get( WndFolderMenu.class, "opt_" + ids.get( i ) );
		return out;
	}

	private WndFolderMenu( Folders.Host host, String cur, Callback done, ArrayList<String> ids ) {
		super( Messages.get( WndFolderMenu.class, "title", Folders.label( cur ) ),
				Messages.get( WndFolderMenu.class, host.readOnly() ? "body_readonly" : "body" ), labels( host, cur, ids ) );
		this.host = host;
		this.cur = cur;
		this.done = done;
		this.ids.addAll( ids );
	}

	public static void show( Folders.Host host, String cur, Callback done ) {
		if (host.readOnly()) {
			display( new WndMessage( Messages.get( WndFolderMenu.class, "body_readonly" ) ) );
			return;
		}
		display( new WndFolderMenu( host, cur, done, new ArrayList<String>() ) );
	}

	private static void display( com.shatteredpixel.shatteredpixeldungeon.ui.Window w ) {
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show( w );
		} else {
			ShatteredPixelDungeon.scene().addToFront( w );
		}
	}

	@Override
	protected void onSelect( int index ) {
		if (index < 0 || index >= ids.size()) return;
		String id = ids.get( index );
		if (id.equals( "new" )) {
			display( new WndTextInput( Messages.get( WndFolderMenu.class, "new_title" ), null, "", Folders.MAX_NAME, false,
					Messages.get( WndFolderMenu.class, "ok" ), Messages.get( WndFolderMenu.class, "opt_cancel" ) ) {
				@Override
				public void onSelect( boolean positive, String text ) {
					String name = Folders.clean( text );
					if (!positive || name.isEmpty()) return;
					String path = Folders.join( cur, name );
					if (Folders.exists( host.allFolders(), path )) {
						display( new WndMessage( Messages.get( WndFolderMenu.class, "exists" ) ) );
						return;
					}
					host.addFolder( path );
					done.onDone( cur );
				}
			} );
		} else if (id.equals( "rename" )) {
			display( new WndTextInput( Messages.get( WndFolderMenu.class, "rename_title" ), null, Folders.leaf( cur ), Folders.MAX_NAME, false,
					Messages.get( WndFolderMenu.class, "ok" ), Messages.get( WndFolderMenu.class, "opt_cancel" ) ) {
				@Override
				public void onSelect( boolean positive, String text ) {
					String name = Folders.clean( text );
					if (!positive || name.isEmpty()) return;
					String target = Folders.join( Folders.parent( cur ), name );
					if (!target.equals( cur ) && Folders.exists( host.allFolders(), target )) {
						display( new WndMessage( Messages.get( WndFolderMenu.class, "exists" ) ) );
						return;
					}
					host.renameFolder( cur, target );
					done.onDone( target );
				}
			} );
		} else if (id.equals( "move" )) {
			display( new WndFolderPick( Messages.get( WndFolderMenu.class, "move_title" ), host.allFolders(), Folders.parent( cur ), cur,
					new WndFolderPick.Callback() {
						@Override
						public void onPick( String path ) {
							moveFolder( host, cur, path, done );
						}
					} ) );
		} else if (id.equals( "delete" )) {
			display( new WndOptions( Messages.get( WndFolderMenu.class, "delete_title" ), Messages.get( WndFolderMenu.class, "delete_body" ),
					Messages.get( WndFolderMenu.class, "delete_yes" ), Messages.get( WndFolderMenu.class, "opt_cancel" ) ) {
				@Override
				protected void onSelect( int i ) {
					if (i == 0) {
						host.deleteFolder( cur );
						done.onDone( Folders.parent( cur ) );
					}
				}
			} );
		}
	}

	public static void moveFolder( Folders.Host host, String path, String destination, Callback done ) {
		if (Folders.within( destination, path ) || host.lockedFolder( path )) {
			display( new WndMessage( Messages.get( WndFolderMenu.class, "bad_move" ) ) );
			return;
		}
		String target = Folders.join( destination, Folders.leaf( path ) );
		if (target.equals( path )) return;
		if (Folders.exists( host.allFolders(), target )) {
			display( new WndMessage( Messages.get( WndFolderMenu.class, "exists" ) ) );
			return;
		}
		host.renameFolder( path, target );
		done.onDone( target );
	}
}
