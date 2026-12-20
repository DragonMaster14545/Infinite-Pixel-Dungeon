package com.shatteredpixel.shatteredpixeldungeon.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.TreeSet;

public class Folders {

	public static final String SEP = "/";
	public static final int MAX_NAME = 40;

	public interface Host {
		ArrayList<String> allFolders();

		void addFolder( String path );

		void renameFolder( String from, String to );

		void deleteFolder( String path );

		boolean readOnly();

		boolean lockedFolder( String path );
	}

	public static String clean( String name ) {
		if (name == null) return "";
		String n = name.replace( SEP, " " ).trim();
		if (n.length() > MAX_NAME) n = n.substring( 0, MAX_NAME ).trim();
		return n;
	}

	public static String join( String cur, String name ) {
		String n = clean( name );
		if (n.isEmpty()) return cur == null ? "" : cur;
		return cur == null || cur.isEmpty() ? n : cur + SEP + n;
	}

	public static String parent( String path ) {
		if (path == null) return "";
		int i = path.lastIndexOf( SEP );
		return i < 0 ? "" : path.substring( 0, i );
	}

	public static String leaf( String path ) {
		if (path == null) return "";
		int i = path.lastIndexOf( SEP );
		return i < 0 ? path : path.substring( i + 1 );
	}

	public static boolean within( String path, String folder ) {
		if (folder == null || folder.isEmpty()) return true;
		if (path == null) return false;
		return path.equals( folder ) || path.startsWith( folder + SEP );
	}

	public static String rebase( String path, String from, String to ) {
		if (path == null) return "";
		if (path.equals( from )) return to;
		if (path.startsWith( from + SEP )) {
			String rest = path.substring( from.length() + 1 );
			return to.isEmpty() ? rest : to + SEP + rest;
		}
		return path;
	}

	public static ArrayList<String> closure( Collection<String> explicit, Collection<String> itemFolders ) {
		TreeSet<String> set = new TreeSet<>();
		ArrayList<String> src = new ArrayList<>();
		if (explicit != null) src.addAll( explicit );
		if (itemFolders != null) src.addAll( itemFolders );
		for (String s : src) {
			if (s == null || s.isEmpty()) continue;
			String p = s;
			while (!p.isEmpty()) {
				set.add( p );
				p = parent( p );
			}
		}
		return new ArrayList<>( set );
	}

	public static ArrayList<String> children( Collection<String> all, String cur ) {
		ArrayList<String> out = new ArrayList<>();
		String c = cur == null ? "" : cur;
		for (String f : all) {
			if (parent( f ).equals( c )) out.add( f );
		}
		Collections.sort( out, String.CASE_INSENSITIVE_ORDER );
		return out;
	}

	public static String label( String path ) {
		return path == null || path.isEmpty() ? SEP : SEP + path;
	}

	public static boolean exists( Collection<String> all, String path ) {
		for (String f : all) if (f.equalsIgnoreCase( path )) return true;
		return false;
	}
}
