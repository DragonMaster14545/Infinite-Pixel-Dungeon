package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class ListRefresh {

	public static void clear( Group group ) {
		if (group == null) return;
		ArrayList<Gizmo> old = new ArrayList<>( group.members );
		group.clear();
		for (Gizmo g : old) {
			if (g != null) g.destroy();
		}
	}

	public static void defer( final Window window, final Runnable task ) {
		if (window.parent == null) {
			task.run();
			return;
		}
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				if (!window.isDestroyed()) task.run();
			}
		} );
	}
}
