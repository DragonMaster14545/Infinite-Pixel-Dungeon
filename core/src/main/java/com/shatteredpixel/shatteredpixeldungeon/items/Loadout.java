package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;

public class Loadout {

    public static final int STOCK_SIZE = 100;
    public static final int MAX_ITEMS = 25;
    public static final int REROLL_COST = 50;
    public static final long RESTOCK_MS = 12L * 60L * 60L * 1000L;

    private static final String STOCK_FILE = "loadout_stock.dat";
    private static final String PACK_FILE = "loadout_pack.dat";

    public static boolean pending = false;

    public static class Entry implements Bundlable {
        public Item item;
        public BigInteger price = BigInteger.ONE;
        public boolean sold = false;

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put("item", item);
            Big.put(bundle, "price", price);
            bundle.put("sold", sold);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            item = (Item) bundle.get("item");
            price = Big.getBig(bundle, "price");
            sold = bundle.getBoolean("sold");
        }
    }

    private static final Generator.Category[] CATEGORIES = {
            Generator.Category.WEAPON, Generator.Category.ARMOR, Generator.Category.MISSILE,
            Generator.Category.WAND, Generator.Category.RING, Generator.Category.ARTIFACT,
            Generator.Category.FOOD, Generator.Category.POTION, Generator.Category.SCROLL,
            Generator.Category.SEED, Generator.Category.STONE,
            Generator.Category.TRINKET, Generator.Category.MODULE
    };
    private static final float[] WEIGHTS = { 4, 3, 2, 2, 2, 1, 2, 4, 4, 1, 1, 1, 1};

    private static ArrayList<Entry> stockCache = null;
    private static long stockedAt = 0L;

    public static ArrayList<Entry> stock() {
        if (stockCache == null) stockCache = loadStock();
        long elapsed = System.currentTimeMillis() - stockedAt;
        if (stockCache.isEmpty() || elapsed >= RESTOCK_MS || elapsed < 0) {
            stockCache = generate();
            stockedAt = System.currentTimeMillis();
            saveStock();
        }
        return stockCache;
    }

    public static long msLeft() {
        if (stockCache == null) stock();
        return Math.max(0L, Math.min(RESTOCK_MS, stockedAt + RESTOCK_MS - System.currentTimeMillis()));
    }

    public static boolean expired() {
        if (stockCache == null) return false;
        long elapsed = System.currentTimeMillis() - stockedAt;
        return elapsed >= RESTOCK_MS || elapsed < 0;
    }

    private static ArrayList<Entry> loadStock() {
        ArrayList<Entry> list = new ArrayList<>();
        stockedAt = 0L;
        try {
            if (FileUtils.fileExists(STOCK_FILE)) {
                Bundle b = FileUtils.bundleFromFile(STOCK_FILE);
                stockedAt = b.getLong("stocked_at");
                Collection<Bundlable> loaded = b.getCollection("entries");
                for (Bundlable o : loaded) {
                    if (o instanceof Entry && ((Entry) o).item != null) list.add((Entry) o);
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static void saveStock() {
        try {
            Bundle b = new Bundle();
            b.put("entries", stockCache == null ? new ArrayList<Entry>() : stockCache);
            b.put("stocked_at", stockedAt);
            FileUtils.bundleToFile(STOCK_FILE, b);
        } catch (Exception ignored) {
        }
    }

    private static ArrayList<Entry> generate() {
        ArrayList<Entry> list = new ArrayList<>();
        Random.pushGenerator();
        try {
            int guard = 0;
            while (list.size() < STOCK_SIZE && guard++ < 200) {
                try {
                    int pick = Random.chances(WEIGHTS);
                    if (pick < 0 || pick >= CATEGORIES.length) continue;
                    Item item = Generator.randomUsingDefaults(CATEGORIES[pick]);
                    if (item == null || item instanceof Gold || item instanceof Ruby) continue;
                    if (item.cursed || item.level().signum() < 0) continue;
                    if (item.stackable && item.quantity().compareTo(BigInteger.valueOf(3)) > 0) item.quantity(BigInteger.valueOf(3));
                    if (item.isUpgradable()) item.identify();
                    Entry e = new Entry();
                    e.item = item;
                    e.price = price(item);
                    list.add(e);
                } catch (Throwable ignored) {
                }
            }
        } finally {
            Random.popGenerator();
        }
        return list;
    }

    public static void reroll() {
        stockCache = generate();
        stockedAt = System.currentTimeMillis();
        saveStock();
    }

    public static BigInteger price(Item item) {
        try {
            return rawPrice(item);
        } catch (Throwable t) {
            return BigInteger.valueOf(5);
        }
    }

    private static BigInteger rawPrice(Item item) {
        int tiers = Math.max(0, Item.Rarity.COMMON.ordinal() - item.rarity.ordinal());
        double lvl = Math.min(1000000d, Math.max(0d, item.level().doubleValue()));
        long p = 3 + 2L * tiers + 2L * (long) Math.sqrt(lvl);
        if (item instanceof Artifact) p += 6;
        else if (item instanceof Wand
                || item instanceof Ring) p += 3;
        else if (item instanceof Weapon
                || item instanceof Armor) p += 2;
        if (item.stackable) p += Math.max(0, item.quantity().intValue() - 1);
        return BigInteger.valueOf(p);
    }

    private static class Pack {
        ArrayList<Item> items = new ArrayList<>();
        ArrayList<Boolean> on = new ArrayList<>();
        ArrayList<BigInteger> paid = new ArrayList<>();
        ArrayList<BigInteger> take = new ArrayList<>();
    }

    private static Pack readPack() {
        Pack p = new Pack();
        try {
            if (FileUtils.fileExists(PACK_FILE)) {
                Bundle b = FileUtils.bundleFromFile(PACK_FILE);
                Collection<Bundlable> loaded = b.getCollection("items");
                boolean[] off = b.contains("off") ? b.getBooleanArray("off") : null;
                String[] paid = b.contains("paid") ? b.getStringArray("paid") : null;
                String[] take = b.contains("take") ? b.getStringArray("take") : null;
                int i = 0;
                for (Bundlable o : loaded) {
                    if (o instanceof Item) {
                        Item item = (Item) o;
                        p.items.add(item);
                        p.on.add(off == null || i >= off.length || !off[i]);
                        BigInteger cost = null;
                        if (paid != null && i < paid.length && paid[i] != null) {
                            try {
                                cost = new BigInteger(paid[i]);
                            } catch (Exception ignored) {
                            }
                        }
                        p.paid.add(cost == null ? price(item) : cost);
                        BigInteger t = BigInteger.ZERO;
                        if (take != null && i < take.length && take[i] != null) {
                            try {
                                t = new BigInteger(take[i]);
                            } catch (Exception ignored) {
                            }
                        }
                        p.take.add(t);
                    }
                    i++;
                }
            }
        } catch (Exception ignored) {
        }
        return p;
    }

    private static boolean writePack(Pack p) {
        try {
            Bundle b = new Bundle();
            b.put("items", p.items);
            boolean[] off = new boolean[p.items.size()];
            String[] paid = new String[p.items.size()];
            String[] take = new String[p.items.size()];
            for (int i = 0; i < off.length; i++) {
                off[i] = !p.on.get(i);
                paid[i] = p.paid.get(i).toString();
                take[i] = p.take.get(i).toString();
            }
            b.put("off", off);
            b.put("paid", paid);
            b.put("take", take);
            FileUtils.bundleToFile(PACK_FILE, b);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static ArrayList<Item> pack() {
        return readPack().items;
    }

    public static boolean isIncluded(int index) {
        Pack p = readPack();
        return index >= 0 && index < p.items.size() && p.on.get(index);
    }

    public static ArrayList<Boolean> included() {
        return readPack().on;
    }

    public static ArrayList<BigInteger> paidList() {
        return readPack().paid;
    }

    public static int includedCount() {
        int n = 0;
        for (boolean b : readPack().on) if (b) n++;
        return n;
    }

    public static boolean setIncluded(int index, boolean value) {
        Pack p = readPack();
        if (index < 0 || index >= p.items.size()) return false;
        if (value && !p.on.get(index) && countOn(p) >= MAX_ITEMS) return false;
        p.on.set(index, value);
        return writePack(p);
    }

    private static int countOn(Pack p) {
        int n = 0;
        for (boolean b : p.on) if (b) n++;
        return n;
    }

    public static BigInteger takeOf(int index) {
        Pack p = readPack();
        return index >= 0 && index < p.take.size() ? p.take.get(index) : BigInteger.ZERO;
    }

    public static boolean setTake(int index, BigInteger amount) {
        Pack p = readPack();
        if (index < 0 || index >= p.items.size()) return false;
        if (amount.signum() <= 0 || amount.compareTo(p.items.get(index).quantity()) >= 0) amount = BigInteger.ZERO;
        p.take.set(index, amount);
        return writePack(p);
    }

    public static boolean setAllIncluded(boolean value) {
        Pack p = readPack();
        int used = 0;
        for (int i = 0; i < p.on.size(); i++) {
            boolean set = value && used < MAX_ITEMS;
            p.on.set(i, set);
            if (set) used++;
        }
        return writePack(p);
    }

    private static int mergeTarget(Pack p, Item item) {
        if (!item.stackable) return -1;
        for (int i = 0; i < p.items.size(); i++) {
            if (p.items.get(i).isSimilar(item)) return i;
        }
        return -1;
    }

    public static String buy(Entry entry) {
        return buy(entry, true);
    }

    public static String buy(Entry entry, boolean inBox) {
        if (entry == null || entry.sold) return "sold";
        Pack p = readPack();
        int target = mergeTarget(p, entry.item);
        if (!RubyBank.spend(entry.price)) return "no_ruby";
        if (target >= 0) {
            p.items.get(target).merge(copyOf(entry.item));
            p.paid.set(target, p.paid.get(target).add(entry.price));
        } else {
            p.items.add(entry.item);
            p.on.add(inBox && countOn(p) < MAX_ITEMS);
            p.paid.add(entry.price);
            p.take.add(BigInteger.ZERO);
        }
        if (!writePack(p)) {
            RubyBank.add(entry.price);
            return "failed";
        }
        entry.sold = true;
        saveStock();
        return null;
    }

    public static boolean canBuy(Entry entry) {
        if (entry == null || entry.sold) return false;
        return entry != null && !entry.sold;
    }

    private static Item copyOf(Item item) {
        Bundle b = new Bundle();
        b.put("i", item);
        return (Item) b.get("i");
    }

    public static BigInteger refund(int index) {
        Pack p = readPack();
        if (index < 0 || index >= p.items.size()) return null;
        Item item = p.items.remove(index);
        p.on.remove(index);
        p.take.remove(index);
        BigInteger back = p.paid.remove(index);
        if (!writePack(p)) return null;
        RubyBank.add(back);
        restoreStock(item);
        return back;
    }

    public static BigInteger refundAll() {
        Pack p = readPack();
        if (p.items.isEmpty()) return BigInteger.ZERO;
        BigInteger total = BigInteger.ZERO;
        for (BigInteger c : p.paid) total = total.add(c);
        ArrayList<Item> old = p.items;
        if (!writePack(new Pack())) return null;
        RubyBank.add(total);
        for (Item item : old) restoreStock(item);
        return total;
    }

    private static void restoreStock(Item item) {
        if (stockCache == null) return;
        BigInteger left = item.quantity();
        boolean changed = false;
        for (Entry e : stockCache) {
            if (left.signum() <= 0) break;
            if (e.sold && e.item != null && e.item.getClass() == item.getClass()
                    && e.item.level().equals(item.level())) {
                e.sold = false;
                left = left.subtract(e.item.quantity());
                changed = true;
            }
        }
        if (changed) saveStock();
    }

    public static void markPending() {
        pending = includedCount() > 0;
    }

    public static boolean consumePending() {
        boolean p = pending;
        pending = false;
        return p;
    }

    public static void deliver(Hero hero) {
        Pack p = readPack();
        if (p.items.isEmpty() || hero == null) return;
        ArrayList<Item> send = new ArrayList<>();
        Pack keep = new Pack();
        for (int i = 0; i < p.items.size(); i++) {
            Item item = p.items.get(i);
            if (p.on.get(i) && send.size() < MAX_ITEMS) {
                BigInteger total = item.quantity();
                BigInteger t = p.take.get(i);
                Item part = t.signum() > 0 && t.compareTo(total) < 0 ? item.split(t) : null;
                if (part != null) {
                    send.add(part);
                    BigInteger rest = total.subtract(t);
                    keep.items.add(item);
                    keep.on.add(true);
                    keep.paid.add(p.paid.get(i).multiply(rest).divide(total));
                    keep.take.add(t.compareTo(rest) < 0 ? t : BigInteger.ZERO);
                } else {
                    send.add(item);
                }
            } else {
                keep.items.add(item);
                keep.on.add(false);
                keep.paid.add(p.paid.get(i));
                keep.take.add(p.take.get(i));
            }
        }
        if (send.isEmpty()) return;
        LoadoutBox box = new LoadoutBox();
        box.fill(send);
        if (!box.collect(hero.belongings.backpack)) {
            Dungeon.level.drop(box, hero.pos).sprite.drop();
        }
        writePack(keep);
    }

    private static boolean tempLabels = false;

    public static void tempLabels() {
        try {
            if (!tempLabels && !labelsReady()) {
                Potion.initColors();
                Scroll.initLabels();
                tempLabels = true;
            }
            refreshLabels();
        } catch (Throwable ignored) {
        }
    }

    private static boolean labelsReady() {
        try {
            java.lang.reflect.Field f = Potion.class.getDeclaredField("handler");
            f.setAccessible(true);
            return f.get(null) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void clearTempLabels() {
        if (tempLabels) {
            tempLabels = false;
            Potion.clearColors();
            Scroll.clearLabels();
        }
    }

    public static void refreshLabels() {
        try {
            if (stockCache != null) {
                for (Entry e : stockCache) refreshItem(e.item);
            }
            for (Item item : pack()) refreshItem(item);
        } catch (Throwable ignored) {
        }
    }

    public static void refreshItem(Item item) {
        if (item instanceof Potion || item instanceof Scroll) item.reset();
    }
}
