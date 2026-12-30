package com.shatteredpixel.shatteredpixeldungeon.currency;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.Big;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStocks;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class StockMarket {

	public static final double[] BASE_RUN = { 20, 50, 120, 300, 800 };
	public static final double[] BASE_PERM = { 4, 12, 30, 90, 250 };
	public static final double[] VOLATILITY = { 0.05, 0.08, 0.12, 0.18, 0.28 };
	public static final double[] MONTHLY_RATE = { 0.02, 0.035, 0.05, 0.065, 0.08 };
	public static final int DAYS_PER_MONTH = 30;
	public static final int DIVIDEND_FULL_SHARES = 100;
	public static final double[] DIVIDEND_TIER_END = { 1, 4, 16 };
	public static final double[] DIVIDEND_TIER_RATE = { 1.0, 0.5, 0.2, 0.05 };
	public static final long LOCK_MIN_PERM = 3 * 24 * 60;
	public static final long LOCK_MIN_RUN = 30;
	public static final int SLIP_PER_MILLE = 1;
	public static final int SLIP_FLOOR_PER_MILLE = 50;
	public static final int[] TIER_COLOR = { 0xB8B8B8, 0x4FD04F, 0x4F8FFF, 0xB04FFF, 0xFFA500 };
	public static final String[] COMPANY_TYPE = { "Holdings", "Corp", "Group", "Industries", "Trust", "Capital", "Works", "Ventures" };

	public static final int BASE_FEE_BP = 500;
	public static final int MIN_FEE_BP = 200;
	public static final double IMPACT_PER_SHARE = 0.004;
	public static final double IMPACT_MAX_TRADE = 0.6;
	public static final double IMPACT_HALF_LIFE_MIN = 120;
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

	public static class Lot {
		public BigInteger qty;
		public long stamp;
	}

	public static class Holding {
		public BigInteger shares = BigInteger.ZERO;
		public BigInteger cost = BigInteger.ZERO;
		public BigDecimal accrued = BigDecimal.ZERO;
		public long stamp = 0;
		public ArrayList<Lot> lots = new ArrayList<>();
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

	public static long monthKey( long millis ) {
		Calendar c = Calendar.getInstance();
		c.setTimeInMillis( millis );
		return c.get( java.util.Calendar.YEAR ) * 12L + c.get( java.util.Calendar.MONTH ) + 1;
	}

	public static long monthEndMillis( long key ) {
		long index = key - 1;
		Calendar c = Calendar.getInstance();
		c.clear();
		c.set( (int) ( ( index + 1 ) / 12 ), (int) ( ( index + 1 ) % 12 ), 1, 0, 0, 0 );
		return c.getTimeInMillis();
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
		private long month = 0;
		private boolean settling = false;

		Market( boolean permanent ) {
			this.permanent = permanent;
		}

		public String currencyId( Company c ) {
			return c.currency;
		}

		public ArrayList<Company> companies() {
			checkMonth();
			return buildCompanies();
		}

		public long month() {
			return month;
		}

		private void checkMonth() {
			if (settling) return;
			if (permanent) loadPerm();
			long now = monthKey( System.currentTimeMillis() );
			if (month == 0) {
				month = now;
				return;
			}
			if (now <= month) return;
			settling = true;
			try {
				settleMonth( now );
			} finally {
				settling = false;
			}
		}

		private void settleMonth( long newMonth ) {
			long endMs = monthEndMillis( month );
			double endMin = endMs / 60000.0;
			ArrayList<Company> list = buildCompanies();
			ArrayList<Object[]> paid = new ArrayList<>();
			for (Company c : list) {
				Holding h = holdings.get( c.id );
				if (h == null) continue;
				BigDecimal div = pendingAt( c, Math.min( endMs, System.currentTimeMillis() ) );
				BigInteger pay = div.setScale( 0, RoundingMode.DOWN ).toBigInteger();
				if (h.shares.signum() > 0) {
					BigInteger close = closePrice( c, endMin );
					BigInteger gross = close.multiply( h.shares );
					pay = pay.add( gross.multiply( BigInteger.valueOf( 10000 - feeBp() ) ).divide( BigInteger.valueOf( 10000 ) ) );
				}
				if (pay.signum() > 0) {
					Currencies.add( c.currency, pay );
					paid.add( new Object[] { c.name, pay, Currencies.displayName( c.currency ) } );
				}
			}
			holdings.clear();
			impacts.clear();
			companies.clear();
			signature = null;
			month = newMonth;
			persist();
			for (Object[] p : paid) {
				GLog.p( Messages.get( WndStocks.class, "expired", p[0], Big.fmt( (BigInteger) p[1] ), p[2] ) );
			}
		}

		private BigInteger closePrice( Company c, double tMin ) {
			double f = Math.max( MIN_FACTOR, Math.min( MAX_FACTOR, trend( c, tMin ) * eventFactor( c, tMin ) ) );
			BigInteger v = basePrice( c ).multiply( BigDecimal.valueOf( f ) ).setScale( 0, RoundingMode.HALF_UP ).toBigInteger();
			return v.signum() <= 0 ? BigInteger.ONE : v;
		}

		private ArrayList<Company> buildCompanies() {
			if (month == 0) month = monthKey( System.currentTimeMillis() );
			if (permanent) {
				loadPerm();
				if (companies.isEmpty()) {
					for (int t = 0; t < 5; t++) {
						Company c = new Company();
						c.id = "perm_" + t;
						c.tier = t;
						c.currency = Currencies.RUBY;
						c.seed = mix( permSeed + t * 7919L + month * 104729L );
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
			String sig = Dungeon.seed + "|" + month + "|" + String.join( ",", ids );
			if (!sig.equals( signature )) {
				signature = sig;
				companies.clear();
				for (String id : ids) {
					Company c = new Company();
					c.id = id;
					c.tier = Math.max( 0, Math.min( 4, RunReward.tierOf( id ) ) );
					c.currency = id;
					c.seed = mix( Dungeon.seed * 31L + id.hashCode() + month * 104729L );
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
			checkMonth();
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
			return MONTHLY_RATE[c.tier] / DAYS_PER_MONTH * (1 + PERK_DIVIDEND[perkLevel( 0 )]);
		}

		public double monthlyRate( Company c ) {
			return dividendRate( c ) * DAYS_PER_MONTH;
		}

		private BigDecimal effectiveCost( Company c, BigInteger cost ) {
			BigDecimal unit = basePrice( c ).multiply( BigDecimal.valueOf( DIVIDEND_FULL_SHARES ) );
			BigDecimal left = new BigDecimal( cost );
			BigDecimal total = BigDecimal.ZERO;
			BigDecimal start = BigDecimal.ZERO;
			for (int i = 0; i <= DIVIDEND_TIER_END.length; i++) {
				BigDecimal end = i < DIVIDEND_TIER_END.length ? unit.multiply( BigDecimal.valueOf( DIVIDEND_TIER_END[i] ) ) : null;
				BigDecimal span = end == null ? left.subtract( start ) : left.min( end ).subtract( start );
				if (span.signum() <= 0) break;
				total = total.add( span.multiply( BigDecimal.valueOf( DIVIDEND_TIER_RATE[i] ) ) );
				if (end == null) break;
				start = end;
			}
			return total;
		}

		public int capDays() {
			return PERK_CAP_DAYS[perkLevel( 3 )];
		}

		public int insightHours() {
			return PERK_INSIGHT_HOURS[perkLevel( 4 )];
		}

		public BigDecimal pending( Company c ) {
			return pendingAt( c, System.currentTimeMillis() );
		}

		private BigDecimal pendingAt( Company c, long nowMs ) {
			Holding h = holding( c );
			if (h.shares.signum() <= 0) return h.accrued;
			double days = Math.max( 0, Math.min( capDays(), (nowMs - h.stamp) / 86400000.0 ) );
			BigDecimal add = effectiveCost( c, h.cost ).multiply( BigDecimal.valueOf( dividendRate( c ) * days ) );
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
			double q = Math.min( IMPACT_MAX_TRADE, qty.min( BigInteger.valueOf( 100000 ) ).doubleValue() * IMPACT_PER_SHARE );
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

		private static final BigInteger THOUSAND = BigInteger.valueOf( 1000 );

		public BigInteger buyCost( Company c, BigInteger qty ) {
			BigInteger factor = THOUSAND.add( qty.multiply( BigInteger.valueOf( SLIP_PER_MILLE ) ) );
			return price( c ).multiply( qty ).multiply( factor ).add( BigInteger.valueOf( 999 ) ).divide( THOUSAND );
		}

		public BigInteger sellPayout( Company c, BigInteger qty ) {
			BigInteger factor = THOUSAND.subtract( qty.multiply( BigInteger.valueOf( SLIP_PER_MILLE ) ) ).max( BigInteger.valueOf( SLIP_FLOOR_PER_MILLE ) );
			return price( c ).multiply( qty ).multiply( factor ).divide( THOUSAND )
					.multiply( BigInteger.valueOf( 10000 - feeBp() ) ).divide( BigInteger.valueOf( 10000 ) );
		}

		public BigInteger maxBuy( Company c ) {
			BigInteger money = Currencies.get( c.currency );
			BigInteger lo = BigInteger.ZERO;
			BigInteger hi = money.divide( price( c ) );
			while (lo.compareTo( hi ) < 0) {
				BigInteger mid = lo.add( hi ).add( BigInteger.ONE ).shiftRight( 1 );
				if (buyCost( c, mid ).compareTo( money ) <= 0) lo = mid;
				else hi = mid.subtract( BigInteger.ONE );
			}
			return lo;
		}

		public long lockMillis() {
			return ( permanent ? LOCK_MIN_PERM : LOCK_MIN_RUN ) * 60000L;
		}

		private void prune( Holding h ) {
			long now = System.currentTimeMillis();
			long lock = lockMillis();
			for (int i = h.lots.size() - 1; i >= 0; i--) {
				if (h.lots.get( i ).stamp + lock <= now) h.lots.remove( i );
			}
		}

		public BigInteger locked( Company c ) {
			Holding h = holding( c );
			prune( h );
			BigInteger sum = BigInteger.ZERO;
			for (Lot l : h.lots) sum = sum.add( l.qty );
			return sum.min( h.shares );
		}

		public BigInteger sellable( Company c ) {
			return holding( c ).shares.subtract( locked( c ) ).max( BigInteger.ZERO );
		}

		public long lockEnds( Company c ) {
			Holding h = holding( c );
			prune( h );
			long best = 0;
			for (Lot l : h.lots) best = Math.max( best, l.stamp + lockMillis() );
			return best;
		}

		public boolean buy( Company c, BigInteger qty ) {
			if (qty.signum() <= 0) return false;
			BigInteger cost = buyCost( c, qty );
			if (!Currencies.spend( c.currency, cost )) return false;
			settle( c );
			Holding h = holding( c );
			h.shares = h.shares.add( qty );
			h.cost = h.cost.add( cost );
			Lot lot = new Lot();
			lot.qty = qty;
			lot.stamp = System.currentTimeMillis();
			h.lots.add( lot );
			bump( c, 1, qty );
			persist();
			return true;
		}

		public BigInteger sell( Company c, BigInteger qty ) {
			Holding h = holding( c );
			if (qty.signum() <= 0 || sellable( c ).compareTo( qty ) < 0) return null;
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
			month = 0;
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
				StringBuilder lots = new StringBuilder();
				for (Lot l : h.lots) lots.append( l.qty ).append( ':' ).append( l.stamp ).append( ';' );
				b.put( prefix + "l_" + e.getKey(), lots.toString() );
			}
			b.put( prefix + "month", Long.toString( month ) );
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
			month = 0;
			try {
				if (b.contains( prefix + "month" )) month = Long.parseLong( b.getString( prefix + "month" ) );
				if (b.contains( prefix + "ids" )) {
					for (String id : b.getStringArray( prefix + "ids" )) {
						Holding h = new Holding();
						h.shares = new BigInteger( b.getString( prefix + "s_" + id ) );
						h.cost = new BigInteger( b.getString( prefix + "c_" + id ) );
						h.accrued = new BigDecimal( b.getString( prefix + "a_" + id ) );
						h.stamp = Long.parseLong( b.getString( prefix + "t_" + id ) );
						if (b.contains( prefix + "l_" + id )) {
							for (String part : b.getString( prefix + "l_" + id ).split( ";" )) {
								int k = part.indexOf( ':' );
								if (k <= 0) continue;
								Lot l = new Lot();
								l.qty = new BigInteger( part.substring( 0, k ) );
								l.stamp = Long.parseLong( part.substring( k + 1 ) );
								h.lots.add( l );
							}
						}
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
