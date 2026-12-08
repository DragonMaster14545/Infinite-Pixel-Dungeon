package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class StockMarket {

	public static final double[] BASE_RUN = { 20, 50, 120, 300, 800 };
	public static final double[] BASE_PERM = { 4, 12, 30, 90, 250 };
	public static final double[] VOLATILITY = { 0.05, 0.08, 0.12, 0.18, 0.28 };
	public static final double[] DIVIDEND_PER_DAY = { 0.004, 0.006, 0.009, 0.013, 0.02 };
	public static final int[] TIER_COLOR = { 0xB8B8B8, 0x4FD04F, 0x4F8FFF, 0xB04FFF, 0xFFA500 };
	public static final String[] COMPANY_TYPE = { "Holdings", "Corp", "Group", "Industries", "Trust", "Capital", "Works", "Ventures" };

	public static final int BASE_FEE_BP = 300;
	public static final int MIN_FEE_BP = 50;
	public static final double IMPACT_PER_SHARE = 0.01;
	public static final double IMPACT_MAX_TRADE = 0.35;
	public static final double IMPACT_HALF_LIFE_MIN = 30;
	public static final double MIN_FACTOR = 0.3;
	public static final double MAX_FACTOR = 4.0;
	public static final int SLOT_MIN = 180;
	public static final int[] PERK_SHARES = { 10, 100, 1000 };
	public static final double[] PERK_DIVIDEND = { 0, 0.10, 0.20, 0.35 };
	public static final int[] PERK_FEE_BP = { 0, 50, 100, 150 };
	public static final double[] PERK_IMPACT = { 1, 0.75, 0.5, 0.25 };
	public static final int[] PERK_CAP_DAYS = { 2, 3, 5, 8 };
	public static final int[] PERK_INSIGHT_HOURS = { 0, 6, 12, 24 };

	private static final String PERM_FILE = "stocks.dat";

	public static final Market RUN = new Market( false );
	public static final Market PERM = new Market( true );

	public static class Company {
		public String id;
		public String name;
		public int tier;
		public String currency;
		public long seed;
	}

	public static class Holding {
		public BigInteger shares = BigInteger.ZERO;
		public BigInteger cost = BigInteger.ZERO;
		public BigDecimal accrued = BigDecimal.ZERO;
		public long stamp = 0;
	}

	public static class Impact {
		public double factor = 1;
		public long stamp = 0;
	}

	public static class Event {
		public long startMin;
		public boolean boom;
		public double magnitude;
		public boolean active;
	}

	private static long mix( long z ) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	public static double nowMin() {
		return System.currentTimeMillis() / 60000.0;
	}

	public static String rarityName( int tier ) {
		return Messages.get( StockMarket.class, "rarity_" + Math.max( 0, Math.min( 4, tier ) ) );
	}

	public static int rarityColor( int tier ) {
		return TIER_COLOR[Math.max( 0, Math.min( 4, tier ) )];
	}

	public static class Market {

		public final boolean permanent;

		private final ArrayList<Company> companies = new ArrayList<>();
		private final HashMap<String, Holding> holdings = new HashMap<>();
		private final HashMap<String, Impact> impacts = new HashMap<>();
		private String signature = null;
		private long permSeed = 0;
		private boolean permLoaded = false;

		Market( boolean permanent ) {
			this.permanent = permanent;
		}

		public String currencyId( Company c ) {
			return c.currency;
		}

		public ArrayList<Company> companies() {
			if (permanent) {
				loadPerm();
				if (companies.isEmpty()) {
					for (int t = 0; t < 5; t++) {
						Company c = new Company();
						c.id = "perm_" + t;
						c.tier = t;
						c.currency = Currencies.RUBY;
						c.seed = mix( permSeed + t * 7919L );
						c.name = companyName( c );
						companies.add( c );
					}
				}
				return companies;
			}
			Currencies.ensureLoaded();
			CurrencyMarket.ensure();
			ArrayList<String> ids = new ArrayList<>();
			for (String id : CurrencyMarket.tradableIds()) {
				CurrencyDef def = Currencies.def( id );
				if (def != null && !def.permanent && !Currencies.isBuiltin( id )) ids.add( id );
			}
			String sig = Dungeon.seed + "|" + String.join( ",", ids );
			if (!sig.equals( signature )) {
				signature = sig;
				companies.clear();
				for (String id : ids) {
					Company c = new Company();
					c.id = id;
					c.tier = Math.max( 0, Math.min( 4, RunReward.tierOf( id ) ) );
					c.currency = id;
					c.seed = mix( Dungeon.seed * 31L + id.hashCode() );
					c.name = companyName( c );
					companies.add( c );
				}
			}
			return companies;
		}

		private String companyName( Company c ) {
			Random.pushGenerator( c.seed );
			try {
				String raw = CurrencyMarket.randomName( c.tier );
				int space = raw.lastIndexOf( ' ' );
				String stem = space > 0 ? raw.substring( 0, space ) : raw;
				return stem + " " + COMPANY_TYPE[Random.Int( COMPANY_TYPE.length )];
			} finally {
				Random.popGenerator();
			}
		}

		public Holding holding( Company c ) {
			Holding h = holdings.get( c.id );
			if (h == null) {
				h = new Holding();
				holdings.put( c.id, h );
			}
			return h;
		}

		public double trend( Company c, double tMin ) {
			long h = mix( c.seed );
			double p1 = 60 + (h & 127);
			double p2 = 700 + ((h >>> 8) & 1023);
			double p3 = 6000 + ((h >>> 20) & 4095);
			double f1 = ((h >>> 34) & 1023) / 1024.0;
			double f2 = ((h >>> 44) & 1023) / 1024.0;
			double f3 = ((h >>> 54) & 1023) / 1024.0;
			double vol = VOLATILITY[c.tier];
			double x = vol * (0.5 * Math.sin( 2 * Math.PI * (tMin / p1 + f1) )
					+ 0.8 * Math.sin( 2 * Math.PI * (tMin / p2 + f2) )
					+ 1.0 * Math.sin( 2 * Math.PI * (tMin / p3 + f3) ));
			long bucket = (long) Math.floor( tMin / 5.0 );
			long n = mix( h ^ (bucket * 0x632BE59BD9B4E019L) );
			x += ((n & 1023) / 1023.0 - 0.5) * vol * 0.4;
			return Math.exp( x );
		}

		public Event eventAt( Company c, long slot ) {
			long e = mix( c.seed ^ (slot * 0x2545F4914F6CDD1DL) );
			if ((e & 0xFF) >= 31) return null;
			Event ev = new Event();
			ev.startMin = slot * SLOT_MIN;
			ev.boom = ((e >>> 8) & 1) == 0;
			double u = ((e >>> 9) & 63) / 63.0;
			ev.magnitude = ev.boom ? 1.25 + u * 0.6 : 0.8 - u * 0.35;
			return ev;
		}

		public double eventFactor( Company c, double tMin ) {
			long slot = (long) Math.floor( tMin / SLOT_MIN );
			Event ev = eventAt( c, slot );
			if (ev == null) return 1;
			double u = (tMin - ev.startMin) / SLOT_MIN;
			return 1 + (ev.magnitude - 1) * Math.sin( Math.PI * Math.max( 0, Math.min( 1, u ) ) );
		}

		public Event currentEvent( Company c ) {
			double t = nowMin();
			Event ev = eventAt( c, (long) Math.floor( t / SLOT_MIN ) );
			if (ev != null) ev.active = true;
			return ev;
		}

		public ArrayList<Event> upcoming( Company c, int hours ) {
			ArrayList<Event> out = new ArrayList<>();
			if (hours <= 0) return out;
			double t = nowMin();
			long first = (long) Math.floor( t / SLOT_MIN ) + 1;
			long last = (long) Math.floor( (t + hours * 60.0) / SLOT_MIN );
			for (long s = first; s <= last; s++) {
				Event ev = eventAt( c, s );
				if (ev != null) out.add( ev );
			}
			return out;
		}

		private double impactFactor( Company c, double tMin ) {
			Impact i = impacts.get( c.id );
			if (i == null) return 1;
			double dt = Math.max( 0, tMin - i.stamp / 60000.0 );
			return 1 + (i.factor - 1) * Math.pow( 0.5, dt / IMPACT_HALF_LIFE_MIN );
		}

		public double factor( Company c, double tMin ) {
			double f = trend( c, tMin ) * eventFactor( c, tMin ) * impactFactor( c, tMin );
			return Math.max( MIN_FACTOR, Math.min( MAX_FACTOR, f ) );
		}

		private BigDecimal basePrice( Company c ) {
			if (permanent) return BigDecimal.valueOf( BASE_PERM[c.tier] );
			return new BigDecimal( CurrencyMarket.scale() ).multiply( BigDecimal.valueOf( BASE_RUN[c.tier] / 32.0 ) );
		}

		public BigInteger price( Company c ) {
			return priceAt( c, nowMin() );
		}

		public BigInteger priceAt( Company c, double tMin ) {
			BigInteger v = basePrice( c ).multiply( BigDecimal.valueOf( factor( c, tMin ) ) )
					.setScale( 0, RoundingMode.HALF_UP ).toBigInteger();
			return v.signum() <= 0 ? BigInteger.ONE : v;
		}

		public int percentChange( Company c, int minutesAgo ) {
			double t = nowMin();
			double a = trend( c, t ) * eventFactor( c, t );
			double b = trend( c, t - minutesAgo ) * eventFactor( c, t - minutesAgo );
			return (int) Math.round( (a / b - 1) * 100 );
		}

		public int perkLevel( int tier ) {
			int best = 0;
			for (Company c : companies()) {
				if (c.tier != tier) continue;
				BigInteger s = holding( c ).shares;
				int lvl = 0;
				for (int i = 0; i < PERK_SHARES.length; i++) {
					if (s.compareTo( BigInteger.valueOf( PERK_SHARES[i] ) ) >= 0) lvl = i + 1;
				}
				best = Math.max( best, lvl );
			}
			return best;
		}

		public int feeBp() {
			return Math.max( MIN_FEE_BP, BASE_FEE_BP - PERK_FEE_BP[perkLevel( 1 )] );
		}

		public double dividendRate( Company c ) {
			return DIVIDEND_PER_DAY[c.tier] * (1 + PERK_DIVIDEND[perkLevel( 0 )]);
		}

		public int capDays() {
			return PERK_CAP_DAYS[perkLevel( 3 )];
		}

		public int insightHours() {
			return PERK_INSIGHT_HOURS[perkLevel( 4 )];
		}

		public BigDecimal pending( Company c ) {
			Holding h = holding( c );
			if (h.shares.signum() <= 0) return h.accrued;
			double days = Math.max( 0, Math.min( capDays(), (System.currentTimeMillis() - h.stamp) / 86400000.0 ) );
			BigDecimal add = new BigDecimal( h.shares.multiply( price( c ) ) )
					.multiply( BigDecimal.valueOf( dividendRate( c ) * days ) );
			return h.accrued.add( add );
		}

		private void settle( Company c ) {
			Holding h = holding( c );
			h.accrued = pending( c );
			h.stamp = System.currentTimeMillis();
		}

		public BigInteger claimable( Company c ) {
			return pending( c ).setScale( 0, RoundingMode.DOWN ).toBigInteger();
		}

		public BigInteger claim( Company c ) {
			Holding h = holding( c );
			BigDecimal total = pending( c );
			BigInteger pay = total.setScale( 0, RoundingMode.DOWN ).toBigInteger();
			if (pay.signum() <= 0) return BigInteger.ZERO;
			h.accrued = total.subtract( new BigDecimal( pay ) );
			h.stamp = System.currentTimeMillis();
			Currencies.add( c.currency, pay );
			persist();
			return pay;
		}

		public BigInteger claimAll() {
			BigInteger total = BigInteger.ZERO;
			ArrayList<Company> list = companies();
			for (Company c : list) total = total.add( claim( c ) );
			return total;
		}

		private void bump( Company c, double direction, BigInteger qty ) {
			double q = Math.min( IMPACT_MAX_TRADE, qty.min( BigInteger.valueOf( 1000 ) ).doubleValue() * IMPACT_PER_SHARE );
			q *= PERK_IMPACT[perkLevel( 2 )];
			Impact i = impacts.get( c.id );
			if (i == null) {
				i = new Impact();
				impacts.put( c.id, i );
			}
			double now = nowMin();
			double current = impactFactor( c, now );
			i.factor = Math.max( 0.5, Math.min( 2.0, current * (1 + direction * q) ) );
			i.stamp = System.currentTimeMillis();
		}

		public BigInteger buyCost( Company c, BigInteger qty ) {
			return price( c ).multiply( qty );
		}

		public BigInteger sellPayout( Company c, BigInteger qty ) {
			return price( c ).multiply( qty ).multiply( BigInteger.valueOf( 10000 - feeBp() ) ).divide( BigInteger.valueOf( 10000 ) );
		}

		public BigInteger maxBuy( Company c ) {
			BigInteger p = price( c );
			return Currencies.get( c.currency ).divide( p );
		}

		public boolean buy( Company c, BigInteger qty ) {
			if (qty.signum() <= 0) return false;
			BigInteger cost = buyCost( c, qty );
			if (!Currencies.spend( c.currency, cost )) return false;
			settle( c );
			Holding h = holding( c );
			h.shares = h.shares.add( qty );
			h.cost = h.cost.add( cost );
			bump( c, 1, qty );
			persist();
			return true;
		}

		public BigInteger sell( Company c, BigInteger qty ) {
			Holding h = holding( c );
			if (qty.signum() <= 0 || h.shares.compareTo( qty ) < 0) return null;
			BigInteger payout = sellPayout( c, qty );
			settle( c );
			BigInteger costPart = h.cost.multiply( qty ).divide( h.shares );
			h.shares = h.shares.subtract( qty );
			h.cost = h.cost.subtract( costPart ).max( BigInteger.ZERO );
			Currencies.add( c.currency, payout );
			bump( c, -1, qty );
			persist();
			return payout;
		}

		public BigInteger value( Company c ) {
			return holding( c ).shares.multiply( price( c ) );
		}

		public void reset() {
			companies.clear();
			holdings.clear();
			impacts.clear();
			signature = null;
		}

		private void persist() {
			if (permanent) savePerm();
		}

		private void put( Bundle b, String prefix ) {
			ArrayList<String> ids = new ArrayList<>();
			for ( Map.Entry<String, Holding> e : holdings.entrySet() ) {
				Holding h = e.getValue();
				if (h.shares.signum() <= 0 && h.accrued.signum() <= 0) continue;
				ids.add( e.getKey() );
				b.put( prefix + "s_" + e.getKey(), h.shares.toString() );
				b.put( prefix + "c_" + e.getKey(), h.cost.toString() );
				b.put( prefix + "a_" + e.getKey(), h.accrued.toString() );
				b.put( prefix + "t_" + e.getKey(), Long.toString( h.stamp ) );
			}
			b.put( prefix + "ids", ids.toArray( new String[0] ) );
			ArrayList<String> imp = new ArrayList<>();
			for ( Map.Entry<String, Impact> e : impacts.entrySet() ) {
				imp.add( e.getKey() );
				b.put( prefix + "if_" + e.getKey(), Double.toString( e.getValue().factor ) );
				b.put( prefix + "it_" + e.getKey(), Long.toString( e.getValue().stamp ) );
			}
			b.put( prefix + "imp", imp.toArray( new String[0] ) );
		}

		private void get( Bundle b, String prefix ) {
			holdings.clear();
			impacts.clear();
			try {
				if (b.contains( prefix + "ids" )) {
					for (String id : b.getStringArray( prefix + "ids" )) {
						Holding h = new Holding();
						h.shares = new BigInteger( b.getString( prefix + "s_" + id ) );
						h.cost = new BigInteger( b.getString( prefix + "c_" + id ) );
						h.accrued = new BigDecimal( b.getString( prefix + "a_" + id ) );
						h.stamp = Long.parseLong( b.getString( prefix + "t_" + id ) );
						holdings.put( id, h );
					}
				}
				if (b.contains( prefix + "imp" )) {
					for (String id : b.getStringArray( prefix + "imp" )) {
						Impact i = new Impact();
						i.factor = Double.parseDouble( b.getString( prefix + "if_" + id ) );
						i.stamp = Long.parseLong( b.getString( prefix + "it_" + id ) );
						impacts.put( id, i );
					}
				}
			} catch (Exception e) {
				holdings.clear();
				impacts.clear();
			}
		}

		private void loadPerm() {
			if (permLoaded) return;
			permLoaded = true;
			try {
				if (FileUtils.fileExists( PERM_FILE )) {
					Bundle b = FileUtils.bundleFromFile( PERM_FILE );
					permSeed = Long.parseLong( b.getString( "seed" ) );
					get( b, "p_" );
				}
			} catch (Exception e) {
				holdings.clear();
				impacts.clear();
			}
			if (permSeed == 0) {
				permSeed = (long) (Math.random() * Long.MAX_VALUE) | 1L;
				savePerm();
			}
		}

		private void savePerm() {
			Bundle b = new Bundle();
			b.put( "seed", Long.toString( permSeed ) );
			put( b, "p_" );
			try {
				FileUtils.bundleToFile( PERM_FILE, b );
			} catch (IOException e) {
				ShatteredPixelDungeon.reportException( e );
			}
		}
	}

	public static void storeRun( Bundle bundle ) {
		RUN.put( bundle, "stk_" );
	}

	public static void restoreRun( Bundle bundle ) {
		RUN.reset();
		RUN.get( bundle, "stk_" );
	}

	public static void resetRun() {
		RUN.reset();
	}
}
