package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.Folders;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class WalletFolders implements Folders.Host {

	public static final WalletFolders INSTANCE = new WalletFolders();

	private static final String FILE = "wallet_folders.dat";

	private final HashMap<String, String> assigned = new HashMap<>();
	private final ArrayList<String> folders = new ArrayList<>();
	private boolean loaded = false;

	private void load() {
		if (loaded) return;
		loaded = true;
		try {
			if (!FileUtils.fileExists( FILE )) return;
			Bundle bundle = FileUtils.bundleFromFile( FILE );
			String[] ids = bundle.contains( "ids" ) ? bundle.getStringArray( "ids" ) : null;
			String[] paths = bundle.contains( "paths" ) ? bundle.getStringArray( "paths" ) : null;
			if (ids != null && paths != null) {
				for (int i = 0; i < Math.min( ids.length, paths.length ); i++) {
					if (paths[i] != null && !paths[i].isEmpty()) assigned.put( ids[i], paths[i] );
				}
			}
			String[] dirs = bundle.contains( "folders" ) ? bundle.getStringArray( "folders" ) : null;
			if (dirs != null) for (String d : dirs) if (d != null && !d.isEmpty() && !folders.contains( d )) folders.add( d );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private void save() {
		Bundle bundle = new Bundle();
		String[] ids = assigned.keySet().toArray( new String[0] );
		String[] paths = new String[ids.length];
		for (int i = 0; i < ids.length; i++) paths[i] = assigned.get( ids[i] );
		bundle.put( "ids", ids );
		bundle.put( "paths", paths );
		bundle.put( "folders", folders.toArray( new String[0] ) );
		try {
			FileUtils.bundleToFile( FILE, bundle );
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException( e );
		}
	}

	public String folderOf( String id ) {
		load();
		String f = assigned.get( id );
		return f == null ? "" : f;
	}

	public void assign( String id, String folder ) {
		load();
		if (folder == null || folder.isEmpty()) assigned.remove( id ); else assigned.put( id, folder );
		save();
	}

	public int countIn( String folder, java.util.Collection<String> ids ) {
		load();
		int c = 0;
		for (String id : ids) if (Folders.within( folderOf( id ), folder )) c++;
		return c;
	}

	@Override
	public ArrayList<String> allFolders() {
		load();
		return Folders.closure( folders, assigned.values() );
	}

	@Override
	public void addFolder( String path ) {
		load();
		if (path == null || path.isEmpty() || Folders.exists( folders, path )) return;
		folders.add( path );
		save();
	}

	@Override
	public void renameFolder( String from, String to ) {
		load();
		ArrayList<String> next = new ArrayList<>();
		for (String f : folders) {
			String r = Folders.rebase( f, from, to );
			if (!next.contains( r )) next.add( r );
		}
		if (!to.isEmpty() && !next.contains( to )) next.add( to );
		folders.clear();
		folders.addAll( next );
		for (String id : new ArrayList<>( assigned.keySet() )) {
			assigned.put( id, Folders.rebase( assigned.get( id ), from, to ) );
		}
		save();
	}

	@Override
	public void deleteFolder( String path ) {
		load();
		if (path.isEmpty()) return;
		String up = Folders.parent( path );
		ArrayList<String> next = new ArrayList<>();
		for (String f : folders) {
			if (f.equals( path )) continue;
			String r = Folders.rebase( f, path, up );
			if (!r.isEmpty() && !next.contains( r )) next.add( r );
		}
		folders.clear();
		folders.addAll( next );
		for (String id : new ArrayList<>( assigned.keySet() )) {
			String r = Folders.rebase( assigned.get( id ), path, up );
			if (r.isEmpty()) assigned.remove( id ); else assigned.put( id, r );
		}
		save();
	}

	@Override
	public boolean readOnly() {
		return false;
	}

	@Override
	public boolean lockedFolder( String path ) {
		return false;
	}
}
