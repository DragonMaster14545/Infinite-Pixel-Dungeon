package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;

public class WaveRecord {

    private static final String FILE = "wavearena.dat";
    private static final String BEST = "best";
    private static final String RUNS = "runs";

    private static int best = 0;
    private static int runs = 0;
    private static boolean loaded = false;

    private static void load(){
        if (loaded) return;
        loaded = true;
        try {
            if (FileUtils.fileExists( FILE )) {
                Bundle b = FileUtils.bundleFromFile( FILE );
                best = b.getInt( BEST );
                runs = b.getInt( RUNS );
            }
        } catch (Exception e) {
            Game.reportException( e );
        }
    }

    private static void save(){
        try {
            Bundle b = new Bundle();
            b.put( BEST, best );
            b.put( RUNS, runs );
            FileUtils.bundleToFile( FILE, b );
        } catch (IOException e) {
            Game.reportException( e );
        }
    }

    public static int best(){
        load();
        return best;
    }

    public static int runs(){
        load();
        return runs;
    }

    public static boolean submit( int clearedWaves ){
        load();
        runs++;
        boolean isBest = clearedWaves > best;
        if (isBest) best = clearedWaves;
        save();
        return isBest;
    }
}
