package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DamageAmplificationBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DanceImmuneBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Godspeed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.DanceTile;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

public class DanceFloor extends Blob implements Hero.Doom {
    private static final int RED = 1;
    private static final int GREEN = 2;
    private static final int BLUE = 3;
    private static final int BLACK = 4;
    private static final int YELLOW = 5;
    private static final int PURPLE = 6;
    private static final int ORANGE = 7;
    private static final int CYAN = 8;
    private static final int WHITE = 9;
    private static final int PINK = 10;
    private static final int TEAL = 11;
    private static final int GRAY = 12;
    private static final int BROWN = 13;
    private static final int GOLD = 14;
    private static final int INDIGO = 15;
    private static final int SILVER = 16;
    private static final int CRIMSON = 17;
    private static final int MINT = 18;
    private static final int LAST_COLOR = MINT;

    private static final int CYCLE_LENGTH = 4;
    private static final int PAUSE_LENGTH = 2;
    private static final int FRAMES = 6;
    private static final int CHARM_RANGE = 4;

    private static final int[] BASE = new int[]{
            0,
            0xff0000, 0x00ff00, 0x0000ff, 0xffffff, 0xffff00, 0xff00ff,
            0xff8800, 0x00ffff, 0xf0f0f0, 0xff88cc, 0x008080, 0x808080,
            0x8b5a2b, 0xffd700, 0x4b0082, 0xc0c0c0, 0xdc143c, 0x66ffbb
    };

    private static final int[] PALETTE = buildPalette();

    private static int[] buildPalette() {
        int[] p = new int[(LAST_COLOR + 1) * 4];
        int[] first = new int[]{
                0xff0000, 0xff3333, 0xcc0000, 0xa12f2f,
                0x0ff00, 0x4aff4a, 0x00b000, 0x199119,
                0x0000ff, 0x3d3dff, 0x0000ad, 0x262696,
                0xffffff, 0xd4d4d4, 0xcfcfcf, 0xa6a6a6,
                0xffff00, 0xffff4a, 0xa3a300, 0x999928,
                0xff00ff, 0xff57ff, 0x730073, 0x8f248f
        };
        for (int i = 0; i < first.length; i++) p[4 + i] = first[i];
        for (int c = PURPLE + 1; c <= LAST_COLOR; c++) {
            int base = BASE[c];
            p[c * 4] = base;
            p[c * 4 + 1] = mix(base, 0xffffff, 0.3f);
            p[c * 4 + 2] = mix(base, 0x000000, 0.25f);
            p[c * 4 + 3] = mix(base, 0x000000, 0.45f);
        }
        return p;
    }

    private static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static void tint(Image icon, int rgb) {
        icon.hardlight(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f);
    }

    private static boolean dangerous(int color) {
        return color == RED || color == BLACK;
    }

    private final SparseArray<DanceTile> tiles = new SparseArray<>();
    private final SparseArray<DanceTile> markers = new SparseArray<>();
    private final HashMap<Integer, int[]> orders = new HashMap<>();
    private int squareSize = -1;

    private int squareSize() {
        if (squareSize < 0) {
            if (Dungeon.branch == Dungeon.BRANCH_BLACK) squareSize = 1;
            else if (Dungeon.depth <= 15) squareSize = 2;
            else if (Dungeon.depth <= 20) squareSize = 3;
            else squareSize = 5;
        }
        return squareSize;
    }

    private int getSquare(int cell, int levelWidth) {
        int size = squareSize();
        int x = cell % levelWidth;
        int y = cell / levelWidth;
        int squaresPerRow = (int) Math.ceil(1f * levelWidth / size);
        return (x / size) + (y / size) * squaresPerRow;
    }

    private int[] order(int square) {
        int[] order = orders.get(square);
        if (order == null) {
            order = new int[LAST_COLOR];
            for (int i = 0; i < order.length; i++) order[i] = i + 1;
            Random.pushGenerator(Dungeon.seed + Dungeon.depth * 131L + square * 7919L + 17);
            for (int i = order.length - 1; i > 0; i--) {
                int j = Random.Int(i + 1);
                int t = order[i];
                order[i] = order[j];
                order[j] = t;
            }
            Random.popGenerator();
            orders.put(square, order);
        }
        return order;
    }

    private static int advance(int[] order, int idx, boolean protect) {
        int n = order.length;
        for (int t = 0; t < n; t++) {
            idx = (idx + 1) % n;
            if (!protect || !dangerous(order[idx])) return idx;
        }
        return idx;
    }

    private static int safeStart(int[] order, int idx) {
        for (int t = 0; t < order.length; t++) {
            if (!dangerous(order[idx])) return idx;
            idx = (idx + 1) % order.length;
        }
        return idx;
    }

    private static int storeData(int color, int time, boolean pause, int idx) {
        return color | (time << 5) | ((pause ? 1 : 0) << 9) | (idx << 10);
    }

    private int colorAt(int cell) {
        return cur[cell].intValue() & 0x1F;
    }

    @Override
    protected void evolve() {
        int width = Dungeon.level.width();
        int heroSquare = getSquare(Dungeon.hero.pos, width);
        HashSet<Char> done = new HashSet<>();

        for (int cell = 0; cell < cur.length; cell++) {
            BigInteger value = cur[cell];
            if (value.signum() == 0) {
                off[cell] = BigInteger.ZERO;
                continue;
            }
            int data = value.intValue();
            int color = data & 0x1F;
            int time = (data >> 5) & 0xF;
            boolean pause = ((data >> 9) & 1) != 0;
            int idx = (data >> 10) & 0x1F;
            int square = getSquare(cell, width);
            int[] order = order(square);
            boolean protect = square == heroSquare;
            if (idx >= order.length) idx = 0;
            if (color < 1 || color > LAST_COLOR) color = order[idx];

            if (time > 1) {
                time--;
            } else {
                pause = !pause;
                if (pause) {
                    time = PAUSE_LENGTH;
                } else {
                    time = CYCLE_LENGTH;
                    idx = advance(order, idx, protect);
                    color = order[idx];
                }
            }
            off[cell] = BigInteger.valueOf(storeData(color, time, pause, idx));
            volume = volume.add(off[cell]);

            if (!pause && !Dungeon.level.solid[cell]) {
                Char character = Actor.findChar(cell);
                if (character != null && done.add(character)) applyEffect(character, color);
            }
            int next = pause ? order[advance(order, idx, protect)] : 0;
            updateCellGraphic(cell, color, next, pause);
        }
    }

    private BigInteger scaled(Char target, int divisor, int flat) {
        if (target == Dungeon.hero) return target.HT.divide(BigInteger.valueOf(divisor)).max(BigInteger.ONE);
        return BigInteger.valueOf((Dungeon.depth / 5 + 1) * (long) flat);
    }

    private void applyEffect(Char target, int color) {
        if (target.buff(DanceImmuneBuff.class) != null) return;
        switch (color) {
            case RED:
                if (target == Dungeon.hero) {
                    RedTracker tracker = target.buff(RedTracker.class);
                    if (tracker == null) {
                        tracker = Buff.affect(target, RedTracker.class, CYCLE_LENGTH + PAUSE_LENGTH);
                        tracker.budget = target.HP.multiply(BigInteger.valueOf(60)).divide(BigInteger.valueOf(100));
                    }
                    BigInteger dmg = target.HT.divide(BigInteger.valueOf(5)).max(BigInteger.ONE).min(tracker.budget);
                    if (dmg.signum() > 0) {
                        tracker.budget = tracker.budget.subtract(dmg);
                        target.damage(dmg, this);
                    }
                } else {
                    target.damage(BigInteger.valueOf((Dungeon.depth / 5 + 1) * 3L), this);
                }
                break;
            case GREEN:
                Buff.prolong(target, DanceSpeed.class, 3f);
                break;
            case BLUE:
                Buff.prolong(target, DancingStun.class, 1f);
                break;
            case BLACK:
                BigInteger deferred = target == Dungeon.hero
                        ? target.HT.divide(BigInteger.valueOf(CYCLE_LENGTH - 1)).max(BigInteger.ONE)
                        : BigInteger.valueOf((Dungeon.depth / 5 + 1) * 5L);
                DancingDeferedDamage d = Buff.affect(target, DancingDeferedDamage.class);
                if (d.damage.compareTo(deferred) < 0) d.prolong(deferred.subtract(d.damage));
                break;
            case YELLOW:
                Buff.prolong(target, RewardBoost.class, 5f);
                break;
            case PURPLE:
                Buff.prolong(target, DancingDoom.class, 3f);
                break;
            case ORANGE:
                Buff.prolong(target, DanceFrenzy.class, 3f);
                break;
            case CYAN:
                BigInteger heal = scaled(target, 20, 2);
                BigInteger room = target.HT.subtract(target.HP);
                heal = heal.min(room);
                if (heal.signum() > 0) {
                    target.HP = target.HP.add(heal);
                    target.sprite.showStatusWithIcon(CharSprite.POSITIVE, heal.toString(), FloatingText.HEALING);
                }
                Buff.prolong(target, DanceRegen.class, 2f);
                break;
            case WHITE:
                for (Buff b : target.buffs()) {
                    if (b.type == Buff.buffType.NEGATIVE) {
                        b.detach();
                        break;
                    }
                }
                Buff.prolong(target, DanceCleanse.class, 2f);
                break;
            case PINK:
                charmStep(target);
                Buff.prolong(target, DanceCharm.class, 2f);
                break;
            case TEAL:
                BigInteger shield = scaled(target, 10, 4);
                Barrier barrier = Buff.affect(target, Barrier.class);
                if (barrier.shielding().compareTo(shield) < 0) barrier.setShield(shield);
                break;
            case GRAY:
                Buff.prolong(target, Cripple.class, 2f);
                break;
            case BROWN:
                Buff.prolong(target, Hex.class, 3f);
                break;
            case GOLD:
                Buff.prolong(target, Vulnerable.class, 3f);
                break;
            case INDIGO:
                Buff.prolong(target, Levitation.class, 3f);
                break;
            case SILVER:
                Buff.prolong(target, Invisibility.class, 3f);
                break;
            case CRIMSON:
                Buff.prolong(target, Weakness.class, 3f);
                break;
            case MINT:
                Buff.prolong(target, Bless.class, 3f);
                break;
        }
    }

    private void charmStep(Char target) {
        Level level = Dungeon.level;
        int width = level.width();
        int own = colorAt(target.pos);
        int tx = target.pos % width;
        int ty = target.pos / width;
        int best = -1;
        int bestDist = Integer.MAX_VALUE;
        for (int dy = -CHARM_RANGE; dy <= CHARM_RANGE; dy++) {
            for (int dx = -CHARM_RANGE; dx <= CHARM_RANGE; dx++) {
                int x = tx + dx;
                int y = ty + dy;
                if (x < 0 || y < 0 || x >= width || y >= level.height()) continue;
                int cell = x + y * width;
                if (cur[cell].signum() == 0 || level.solid[cell]) continue;
                if (colorAt(cell) == own) continue;
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                if (dist < bestDist) {
                    bestDist = dist;
                    best = cell;
                }
            }
        }
        if (best < 0) return;
        int bx = best % width;
        int by = best / width;
        ArrayList<Integer> options = new ArrayList<>();
        for (int n : PathFinder.NEIGHBOURS8) {
            int c = target.pos + n;
            if (!level.insideMap(c) || !level.passable[c] || level.avoid[c] || Actor.findChar(c) != null) continue;
            int cx = c % width;
            int cy = c / width;
            if (Math.abs(cx - tx) > 1) continue;
            int newDist = Math.max(Math.abs(bx - cx), Math.abs(by - cy));
            if (newDist < bestDist) options.add(c);
        }
        if (options.isEmpty()) return;
        target.move(options.get(Random.Int(options.size())));
        if (target == Dungeon.hero) Dungeon.observe();
    }

    private void clearCell(int cell) {
        DanceTile img = tiles.get(cell);
        if (img != null) {
            img.killAndErase();
            tiles.remove(cell);
        }
        DanceTile mark = markers.get(cell);
        if (mark != null) {
            mark.killAndErase();
            markers.remove(cell);
        }
    }

    private void updateCellGraphic(int cell, int colorIndex, int nextIndex, boolean telegraph) {
        if (colorIndex == 0 || !Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell]) {
            clearCell(cell);
            return;
        }

        // base tile
        DanceTile img = tiles.get(cell);
        if (img == null) {
            img = new DanceTile(cell);
            if (!GameScene.lowEffect(img)) return;
            tiles.put(cell, img);
        }
        img.color(PALETTE[colorIndex * 4 + Random.Int(4)]);
        img.setFrame((colorIndex - 1) % FRAMES);
        img.alpha(telegraph ? 0.25f : 0.5f);
        img.visible = true;

        // small indicator
        DanceTile mark = markers.get(cell);
        if (telegraph && nextIndex != 0) {
            if (mark == null) {
                mark = new DanceTile(cell);
                if (!GameScene.lowEffect(mark)) return;

                final float size = mark.width();
                final float s = 0.4f;
                final float pad = size * 0.06f;
                mark.origin.set(0f, 0f);
                mark.scale.set(s);
                mark.x += pad;
                mark.y += size - size * s - pad;

                markers.put(cell, mark);
            }
            mark.color(PALETTE[nextIndex * 4]);
            mark.setFrame((nextIndex - 1) % FRAMES);
            mark.alpha(0.45f);
            mark.visible = true;
        } else if (mark != null) {
            mark.killAndErase();
            markers.remove(cell);
        }
    }

    public void updateFov() {
        int width = Dungeon.level.width();
        int heroSquare = getSquare(Dungeon.hero.pos, width);
        for (int i = 0; i < cur.length; i++) {
            int data = cur[i].intValue();
            int color = data & 0x1F;
            if (color == 0) {
                clearCell(i);
                continue;
            }
            boolean pause = ((data >> 9) & 1) != 0;
            int idx = (data >> 10) & 0x1F;
            int square = getSquare(i, width);
            int[] order = order(square);
            if (idx >= order.length) idx = 0;
            int next = pause ? order[advance(order, idx, square == heroSquare)] : 0;
            updateCellGraphic(i, color, next, pause);
        }
    }

    @Override
    public void seed(Level level, int cell, BigInteger amount) {
        if (volume.compareTo(BigInteger.ZERO) > 0) return;
        if (cur == null) cur = Big.newArray(level.length());
        if (off == null) off = Big.newArray(cur.length);

        int width = level.width();
        for (int i = 0; i < cur.length; i++) {
            if (!level.insideMap(i) || level.solid[i]) continue;   // skip border and walls

            int square = getSquare(i, width);
            int[] order = order(square);
            Random.pushGenerator(Dungeon.seed + Dungeon.depth * 211L + square * 3571L);
            int idx = safeStart(order, Random.Int(order.length));
            Random.popGenerator();
            cur[i] = BigInteger.valueOf(storeData(order[idx], 0, false, idx));
            volume = volume.add(cur[i]);
            area.union(i % width, i / width);
        }
    }

    public int patch(Level level, int center, int radius) {
        if (cur == null) cur = Big.newArray(level.length());
        if (off == null) off = Big.newArray(cur.length);
        int width = level.width();
        int cx = center % width;
        int cy = center / width;
        int added = 0;
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                int x = cx + dx;
                int y = cy + dy;
                if (x < 0 || y < 0 || x >= width || y >= level.height()) continue;
                int cell = x + y * width;
                if (!level.insideMap(cell) || level.solid[cell]) continue;
                if (cur[cell].signum() != 0) continue;
                int[] order = order(getSquare(cell, width));
                int idx = safeStart(order, Random.Int(order.length));
                cur[cell] = BigInteger.valueOf(storeData(order[idx], 0, false, idx));
                volume = volume.add(cur[cell]);
                area.union(x, y);
                added++;
            }
        }
        return added;
    }

    public static int splat(Level level, int center, int radius) {
        DanceFloor floor = (DanceFloor) level.blobs.get(DanceFloor.class);
        boolean fresh = floor == null;
        if (fresh) {
            floor = new DanceFloor();
            if (Actor.curActorPriority() < floor.actPriority) {
                floor.spend(1f);
            }
            level.blobs.put(DanceFloor.class, floor);
        }
        int added = floor.patch(level, center, radius);
        if (fresh) {
            GameScene.add(floor);
        }
        return added;
    }

    public String tileDesc(int cell) {
        if (cur[cell].signum() == 0) return null;
        int data = cur[cell].intValue();
        int curColor = data & 0x1F;
        if (curColor < 1 || curColor > LAST_COLOR) return null;
        int idx = (data >> 10) & 0x1F;
        int[] order = order(getSquare(cell, Dungeon.level.width()));
        if (idx >= order.length) idx = 0;
        int nextColor = order[advance(order, idx, false)];
        return Messages.get(this, "desc",
                Messages.get(this, "color_" + curColor + "_name"),
                Messages.get(this, "color_" + curColor + "_desc"),
                Messages.get(this, "color_" + nextColor + "_name")
        );
    }

    @Override
    public void onDeath() {
        Dungeon.fail(getClass());
        GLog.i(Messages.get(this, "ondeath"));
    }

    private static int turnsLeft(FlavourBuff buff) {
        return Math.max(1, (int) Math.ceil(buff.visualcooldown()));
    }

    public static class RedTracker extends FlavourBuff {
        public BigInteger budget = BigInteger.ZERO;

        private static final String BUDGET = "budget";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            Big.put(bundle, BUDGET, budget);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            budget = Big.getBig(bundle, BUDGET);
        }
    }

    public static abstract class TileBuff extends FlavourBuff {
        protected abstract int iconId();

        protected abstract int tintColor();

        @Override
        public int icon() {
            return iconId();
        }

        @Override
        public void tintIcon(Image icon) {
            tint(icon, tintColor());
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(turnsLeft(this));
        }

        @Override
        public String toString() {
            return Messages.get(this, "name");
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", turnsLeft(this));
        }
    }

    public static class DancingStun extends Paralysis {
        @Override
        public void processDamage(BigInteger damage) {
        }

        @Override
        public float iconFadePercent() {
            return 0;
        }

        @Override
        public void tintIcon(Image icon) {
            tint(icon, 0x4466ff);
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(turnsLeft(this));
        }

        @Override
        public String toString() {
            return Messages.get(this, "name");
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", turnsLeft(this));
        }
    }

    public static class DancingDoom extends TileBuff implements DamageAmplificationBuff {
        {
            type = buffType.NEGATIVE;
        }

        @Override
        public void fx(boolean on) {
            if (on) target.sprite.add(CharSprite.State.DARKENED);
            else if (target.invisible == 0) target.sprite.remove(CharSprite.State.DARKENED);
        }

        @Override
        protected int iconId() {
            return BuffIndicator.CORRUPT;
        }

        @Override
        protected int tintColor() {
            return 0xcc44ff;
        }

        @Override
        public double damageMultiplier() {
            return 2f;
        }
    }

    public static class DancingDeferedDamage extends Viscosity.DeferedDamage {
        @Override
        public void tintIcon(Image icon) {
            tint(icon, 0x9999aa);
        }

        @Override
        public String toString() {
            return Messages.get(this, "name");
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", damage.toString());
        }
    }

    public static class RewardBoost extends TileBuff {
        {
            type = buffType.POSITIVE;
        }

        @Override
        protected int iconId() {
            return BuffIndicator.UPGRADE;
        }

        @Override
        protected int tintColor() {
            return 0xffee33;
        }
    }

    public static class DanceSpeed extends Godspeed {
        @Override
        public void tintIcon(Image icon) {
            tint(icon, 0x44ff66);
        }
    }

    public static class DanceFrenzy extends TileBuff implements DamageAmplificationBuff {
        @Override
        protected int iconId() {
            return BuffIndicator.RAGE;
        }

        @Override
        protected int tintColor() {
            return 0xff8800;
        }

        @Override
        public double damageMultiplier() {
            return 1.25d;
        }
    }

    public static class DanceRegen extends TileBuff {
        {
            type = buffType.POSITIVE;
        }

        @Override
        protected int iconId() {
            return BuffIndicator.HEALING;
        }

        @Override
        protected int tintColor() {
            return 0x33ffff;
        }
    }

    public static class DanceCleanse extends TileBuff {
        {
            type = buffType.POSITIVE;
        }

        @Override
        protected int iconId() {
            return BuffIndicator.IMMUNITY;
        }

        @Override
        protected int tintColor() {
            return 0xffffff;
        }
    }

    public static class DanceCharm extends TileBuff {
        @Override
        protected int iconId() {
            return BuffIndicator.HEART;
        }

        @Override
        protected int tintColor() {
            return 0xff88cc;
        }
    }
}
