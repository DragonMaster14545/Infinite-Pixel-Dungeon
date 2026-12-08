package com.shatteredpixel.shatteredpixeldungeon.utils;

import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

public final class Big {

	private Big(){}

	public static final MathContext MC = MathContext.DECIMAL128;
	private static final BigInteger LMIN = BigInteger.valueOf(Long.MIN_VALUE);
	private static final BigInteger LMAX = BigInteger.valueOf(Long.MAX_VALUE);

	public static BigInteger of(long v){ return BigInteger.valueOf(v); }

	
	public static BigInteger of(double v){
		if (Double.isNaN(v)) return BigInteger.ZERO;
		if (Double.isInfinite(v)) return v > 0 ? LMAX : LMIN;
		if (Math.abs(v) < 9.0e18) return BigInteger.valueOf((long) v);
		return new BigDecimal(v).toBigInteger();
	}
	public static BigInteger of(float v){ return of((double) v); }

	public static BigInteger roundD(double d){
		if (Double.isNaN(d)) return BigInteger.ZERO;
		return of(Math.floor(d + 0.5));
	}

	public static float ratio(BigInteger a, BigInteger b){
		return (float) ratioD(a, b);
	}

	public static double ratioD(BigInteger a, BigInteger b){
		if (b.signum() == 0) return 0d;
		int ab = a.bitLength(), bb = b.bitLength();
		if (ab < 53 && bb < 53) return (double) a.longValue() / (double) b.longValue();
		int sh = Math.max(ab, bb) - 960;
		if (sh > 0){
			a = a.shiftRight(sh);
			b = b.shiftRight(sh);
			if (b.signum() == 0) return a.signum() == 0 ? 0d : Double.MAX_VALUE * a.signum();
		}
		return a.doubleValue() / b.doubleValue();
	}

	public static int satInt(BigInteger b){
		if (b.bitLength() < 32) return b.intValue();
		return b.signum() > 0 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
	}

	public static BigInteger isqrt(BigInteger n){
		if (n.signum() <= 0) return BigInteger.ZERO;
		if (n.bitLength() < 63) return BigInteger.valueOf((long) Math.floor(Math.sqrt((double) n.longValue())));
		BigInteger x = BigInteger.ONE.shiftLeft((n.bitLength() + 1) / 2);
		while (true){
			BigInteger y = x.add(n.divide(x)).shiftRight(1);
			if (y.compareTo(x) >= 0) break;
			x = y;
		}
		while (x.multiply(x).compareTo(n) > 0) x = x.subtract(BigInteger.ONE);
		while (x.add(BigInteger.ONE).multiply(x.add(BigInteger.ONE)).compareTo(n) <= 0) x = x.add(BigInteger.ONE);
		return x;
	}

	private static final String[] SUF = {"", "K", "M", "B", "T", "Qa", "Qi", "Sx", "Sp", "Oc", "No", "Dc", "Ud", "Dd", "Td", "Qad", "Qid", "Sxd", "Spd", "Ocd", "Nod", "Vg"};

	private static final int FMT_CACHE = 24;
	private static final BigInteger[] fmtKeys = new BigInteger[FMT_CACHE];
	private static final String[] fmtVals = new String[FMT_CACHE];
	private static int fmtNext = 0;
	private static final double LOG10_2 = Math.log10(2d);

	public static String fmt(BigInteger v){
		if (v == null) return "0";
		for (int i = 0; i < FMT_CACHE; i++){
			if (fmtKeys[i] == v) return fmtVals[i];
		}
		String out = fmtUncached(v);
		fmtKeys[fmtNext] = v;
		fmtVals[fmtNext] = out;
		fmtNext = (fmtNext + 1) % FMT_CACHE;
		return out;
	}

	private static String fmtUncached(BigInteger v){
		String sign = v.signum() < 0 ? "-" : "";
		int bl = v.bitLength();
		if (bl < 200) return fromDigits(sign, v.abs().toString());
		int shift = bl - 62;
		long top = v.abs().shiftRight(shift).longValue();
		double lg = Math.log10((double) top) + shift * LOG10_2;
		int e10 = (int) Math.floor(lg);
		double mant = Math.pow(10d, lg - e10);
		if (mant < 1d){ mant *= 10d; e10--; }
		if (mant >= 10d){ mant /= 10d; e10++; }
		int three = (int) Math.min(999d, Math.max(100d, Math.floor(mant * 100d)));
		return sign + head( Integer.toString(three), e10 );
	}

	private static String head(String three, int e10){
		int idx = e10 / 3;
		if (idx < SUF.length){
			int lead = e10 - 3 * idx + 1;
			String m = three.substring(0, lead);
			int e = three.length();
			while (e > lead && three.charAt(e - 1) == '0') e--;
			String f = three.substring(lead, e);
			if (!f.isEmpty()) m += "." + f;
			return m + SUF[idx];
		}
		return three.charAt(0) + "." + three.substring(1, 3) + "e" + e10;
	}

	private static String fromDigits(String sign, String s){
		int len = s.length();
		if (len <= 4) return sign + s;
		int idx = (len - 1) / 3;
		String m;
		String suffix;
		if (idx < SUF.length){
			int lead = len - 3 * idx;
			m = s.substring(0, lead);
			int dec = Math.max(0, 3 - lead);
			if (dec > 0){
				int e = lead + dec;
				while (e > lead && s.charAt(e - 1) == '0') e--;
				String f = s.substring(lead, e);
				if (!f.isEmpty()) m += "." + f;
			}
			suffix = SUF[idx];
		} else {
			m = s.substring(0, 1) + "." + s.substring(1, 3);
			suffix = "e" + (len - 1);
		}
		return sign + m + suffix;
	}

	private static final java.util.regex.Pattern NUM = java.util.regex.Pattern.compile("(?<![\\w.#])\\d{5,}(?![\\w]|\\.\\d)");

	public static String fmtText(String t){
		if (t == null || t.length() < 5) return t;
		int run = 0;
		boolean any = false;
		for (int i = 0, n = t.length(); i < n; i++){
			char c = t.charAt(i);
			if (c >= '0' && c <= '9'){ if (++run >= 5){ any = true; break; } }
			else run = 0;
		}
		if (!any) return t;
		java.util.regex.Matcher m = NUM.matcher(t);
		StringBuffer sb = new StringBuffer();
		while (m.find()) m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(fromDigits("", m.group())));
		m.appendTail(sb);
		return sb.toString();
	}

	public static BigInteger parse(String t){
		t = t.trim();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("([+-]?)(\\d*\\.?\\d+)([A-Za-z]*)").matcher(t);
		if (!m.matches()) throw new NumberFormatException(t);
		BigDecimal v = new BigDecimal(m.group(2));
		String suf = m.group(3);
		if (!suf.isEmpty()){
			int idx = -1;
			for (int i = 1; i < SUF.length; i++) if (SUF[i].equalsIgnoreCase(suf)) { idx = i; break; }
			if (idx > 0) v = v.scaleByPowerOfTen(3 * idx);
			else throw new NumberFormatException(t);
		}
		BigInteger r = v.toBigInteger();
		return m.group(1).equals("-") ? r.negate() : r;
	}

	public static final int PARTICLE_CAP = 40;

	public static int particles(double v){
		if (Double.isNaN(v) || v <= 0) return 0;
		return (int) Math.min(v, PARTICLE_CAP);
	}

	public static int particles(int v){
		return Math.max(0, Math.min(v, PARTICLE_CAP));
	}

	public static int particles(BigInteger v){
		if (v == null || v.signum() <= 0) return 0;
		return v.compareTo(PCAP) > 0 ? PARTICLE_CAP : v.intValue();
	}

	public static BigInteger trunc(BigDecimal d){ return d.toBigInteger(); }

	
	private static final BigDecimal HALF = new BigDecimal("0.5");
	private static final BigInteger PCAP = BigInteger.valueOf(PARTICLE_CAP);
	public static BigInteger round(BigDecimal d){
		return d.add(HALF).setScale(0, RoundingMode.FLOOR).toBigInteger();
	}
	public static BigInteger round(BigInteger b){ return b; }

	public static BigDecimal ceil(BigDecimal d){ return d.setScale(0, RoundingMode.CEILING); }
	public static BigDecimal floor(BigDecimal d){ return d.setScale(0, RoundingMode.FLOOR); }
	public static BigDecimal ceil(BigInteger b){ return new BigDecimal(b); }
	public static BigDecimal floor(BigInteger b){ return new BigDecimal(b); }

	public static BigDecimal dec(BigInteger b){ return new BigDecimal(b); }
	public static BigDecimal dec(BigDecimal b){ return b; }
	public static BigDecimal dec(long v){ return BigDecimal.valueOf(v); }
	public static BigDecimal dec(int v){ return BigDecimal.valueOf(v); }
	public static BigDecimal dec(double v){
		if (Double.isNaN(v) || Double.isInfinite(v)) return BigDecimal.ZERO;
		return BigDecimal.valueOf(v);
	}
	public static BigDecimal dec(float v){
		if (Float.isNaN(v) || Float.isInfinite(v)) return BigDecimal.ZERO;
		return new BigDecimal(Float.toString(v));
	}

	public static BigDecimal div(BigDecimal a, BigDecimal b){
		if (b.signum() == 0) return a.signum() == 0 ? BigDecimal.ZERO : new BigDecimal(a.signum() > 0 ? Float.MAX_VALUE : -Float.MAX_VALUE);
		return a.divide(b, MC);
	}

	
	public static long toLong(BigInteger b){
		if (b.bitLength() < 64) return b.longValue();
		return b.signum() > 0 ? Long.MAX_VALUE : Long.MIN_VALUE;
	}
	
	public static int toInt(BigInteger b){
		if (b.bitLength() < 32) return b.intValue();
		return b.signum() > 0 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
	}
	public static int toInt(BigDecimal b){ return toInt(b.toBigInteger()); }

	public static boolean fitsLong(BigInteger b){ return b.bitLength() < 64; }

	public static BigInteger[] newArray(int n){
		BigInteger[] a = new BigInteger[n];
		java.util.Arrays.fill(a, BigInteger.ZERO);
		return a;
	}

	public static BigInteger getBig(Bundle b, String key){
		if (!b.contains(key)) return BigInteger.ZERO;
		String s = b.getString(key);
		if (s == null || s.isEmpty()) return BigInteger.ZERO;
		try { return new BigInteger(s.trim()); }
		catch (NumberFormatException e){
			try { return new BigDecimal(s.trim()).toBigInteger(); }
			catch (NumberFormatException e2){ return BigInteger.ZERO; }
		}
	}
	public static void put(Bundle b, String key, BigInteger v){
		b.put(key, v == null ? "0" : v.toString());
	}
	public static BigInteger[] getBigArray(Bundle b, String key){
		if (!b.contains(key)) return new BigInteger[0];
		String[] s = null;
		try { s = b.getStringArray(key); } catch (Exception e){ s = null; }
		if (s == null || s.length == 0){
			try {
				long[] l = b.getLongArray(key);
				if (l != null && l.length > 0){
					BigInteger[] old = new BigInteger[l.length];
					for (int i = 0; i < l.length; i++) old[i] = BigInteger.valueOf(l[i]);
					return old;
				}
			} catch (Exception e){
			}
		}
		if (s == null) return new BigInteger[0];
		BigInteger[] out = new BigInteger[s.length];
		for (int i = 0; i < s.length; i++){
			try { out[i] = new BigInteger(s[i].trim()); } catch (Exception e){ out[i] = BigInteger.ZERO; }
		}
		return out;
	}
	public static void putArray(Bundle b, String key, BigInteger[] v){
		String[] s = new String[v.length];
		for (int i = 0; i < v.length; i++) s[i] = v[i] == null ? "0" : v[i].toString();
		b.put(key, s);
	}

	private static BigInteger uniform(BigInteger bound){
		if (bound.signum() <= 0) return BigInteger.ZERO;
		if (fitsLong(bound)) return BigInteger.valueOf(Random.Long(bound.longValue()));
		int bits = bound.bitLength();
		BigInteger r;
		do {
			r = BigInteger.ZERO;
			for (int i = 0; i < bits; i += 62){
				r = r.shiftLeft(62).or(BigInteger.valueOf(Random.Long(1L << 62)));
			}
			r = r.shiftRight(((bits + 61) / 62) * 62 - bits);
		} while (r.compareTo(bound) >= 0);
		return r;
	}

	
	public static BigInteger range(BigInteger min, BigInteger max){
		if (fitsLong(min) && fitsLong(max)) return BigInteger.valueOf(Random.LongRange(min.longValue(), max.longValue()));
		if (max.compareTo(min) < 0) return min;
		return min.add(uniform(max.subtract(min).add(BigInteger.ONE)));
	}

	
	public static BigInteger normalRange(BigInteger min, BigInteger max){
		if (fitsLong(min) && fitsLong(max) && fitsLong(max.subtract(min))) {
			return BigInteger.valueOf(Random.NormalLongRange(min.longValue(), max.longValue()));
		}
		if (max.compareTo(min) < 0) return min;
		BigInteger span = max.subtract(min);
		BigInteger a = uniform(span.add(BigInteger.ONE));
		BigInteger b = uniform(span.add(BigInteger.ONE));
		return min.add(a.add(b).shiftRight(1));
	}

	public static BigInteger invNormalRange(BigInteger min, BigInteger max){
		if (fitsLong(min) && fitsLong(max) && fitsLong(max.subtract(min))) {
			return BigInteger.valueOf(Random.InvNormalLongRange(min.longValue(), max.longValue()));
		}
		return range(min, max);
	}
}
