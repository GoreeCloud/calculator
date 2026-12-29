package com.goreecloud.calculator.math;

import java.math.BigInteger;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BooleanSupplier;

/** Bounded exact rational arithmetic. No I/O or evaluation of executable code. */
public final class MathEngine {
    private MathEngine() {}
    public enum Code { SYNTAX, DIVISION_BY_ZERO, LIMIT, DOMAIN, CANCELLED }
    public static final class Failure extends IllegalArgumentException {
        private static final long serialVersionUID = 1L;
        public final Code code;
        Failure(Code code) { super(code.name()); this.code = code; }
    }
    private static Failure fail(Code code) { return new Failure(code); }
    private static final int BITS = 8192, MAX_INPUT = 4096, MAX_DEPTH = 48, MAX_OPS = 1024;
    public static final class Value {
        private final BigInteger n, d;
        private Value(BigInteger n, BigInteger d) {
            if (d.signum() == 0) throw fail(Code.DIVISION_BY_ZERO);
            if (d.signum() < 0) { n=n.negate(); d=d.negate(); }
            BigInteger g=n.gcd(d);
            n=n.divide(g); d=d.divide(g);
            if(n.bitLength()>BITS || d.bitLength()>BITS) throw fail(Code.LIMIT);
            this.n=n; this.d=d;
        }
        public String exact() { return d.equals(BigInteger.ONE) ? n.toString() : n+"/"+d; }
        public String decimal(int places, RoundingMode rounding) {
            if (places<0 || places>512 || rounding==null) throw fail(Code.LIMIT);
            try { return new BigDecimal(n).divide(new BigDecimal(d),places,rounding).toPlainString(); }
            catch (ArithmeticException e) { throw fail(Code.DOMAIN); }
        }
        private Value add(Value b) { return new Value(n.multiply(b.d).add(b.n.multiply(d)),d.multiply(b.d)); }
        private Value negate() { return new Value(n.negate(),d); }
        private Value multiply(Value b) { return new Value(n.multiply(b.n),d.multiply(b.d)); }
        private Value divide(Value b) { return new Value(n.multiply(b.d),d.multiply(b.n)); }
        private Value pow(Value b, Parser p) {
            if (!b.d.equals(BigInteger.ONE)) throw fail(Code.DOMAIN);
            if (b.n.abs().compareTo(BigInteger.valueOf(1024))>0) throw fail(Code.LIMIT);
            int exponent=b.n.intValue();
            if (exponent==0 && n.signum()==0) throw fail(Code.DOMAIN);
            Value factor=exponent<0 ? new Value(d,n) : this;
            Value result=integer(1);
            int k=Math.abs(exponent);
            while(k>0) {
                p.tick();
                if((k&1)!=0) result=result.multiply(factor);
                k>>=1;
                if(k>0) factor=factor.multiply(factor);
            }
            return result;
        }
    }
    private static Value integer(long n) { return new Value(BigInteger.valueOf(n),BigInteger.ONE); }
    public static Value evaluate(String expression) { return evaluate(expression,()->false); }
    public static Value evaluate(String expression, BooleanSupplier cancelled) {
        if(expression==null || cancelled==null) throw fail(Code.SYNTAX);
        if(expression.length()>MAX_INPUT) throw fail(Code.LIMIT);
        Parser p=new Parser(expression,cancelled);
        Value v=p.sum(0);
        p.space();
        if(p.i!=expression.length()) throw fail(Code.SYNTAX);
        p.tick();
        return v;
    }
    private static final class Parser {
        final String s; final BooleanSupplier cancelled; int i,ops;
        Parser(String s, BooleanSupplier c) {this.s=s;cancelled=c;}
        void tick() { if(cancelled.getAsBoolean() || Thread.currentThread().isInterrupted()) throw fail(Code.CANCELLED); if(++ops>MAX_OPS) throw fail(Code.LIMIT); }
        void depth(int d) { if(d>MAX_DEPTH) throw fail(Code.LIMIT); }
        void space() { while(i<s.length() && (s.charAt(i)==' ' || s.charAt(i)=='\t')) i++; }
        boolean take(char c) { space(); if(i<s.length() && s.charAt(i)==c){i++;return true;}return false; }
        Value sum(int d) {
            depth(d); Value v=product(d);
            while(true) { if(take('+')) {tick();v=v.add(product(d));}
                else if(take('-')||take('−')) {tick();v=v.add(product(d).negate());} else return v; }
        }
        Value product(int d) {
            Value v=unary(d);
            while(true) { if(take('*')||take('×')) {tick();v=v.multiply(unary(d));}
                else if(take('/')||take('÷')) {tick();v=v.divide(unary(d));} else return v; }
        }
        Value unary(int d) {
            depth(d);tick();
            if(take('+')) return unary(d+1);
            if(take('-')||take('−')) return unary(d+1).negate();
            return power(d);
        }
        Value power(int d) {
            Value v=primary(d);
            if(take('%')) {tick();v=v.divide(integer(100));}
            if(take('^')) {tick();v=v.pow(unary(d+1),this);}
            return v;
        }
        boolean digit() {return i<s.length() && s.charAt(i)>='0' && s.charAt(i)<='9';}
        Value primary(int d) {
            depth(d);tick();
            if(take('(')) {Value v=sum(d+1);if(!take(')')) throw fail(Code.SYNTAX);return v;}
            space(); int start=i, digits=0;
            while(digit()){i++;digits++;}
            if(i<s.length() && s.charAt(i)=='.'){i++;while(digit()){i++;digits++;}}
            if(digits==0) throw fail(Code.SYNTAX);
            if(digits>512) throw fail(Code.LIMIT);
            if(i<s.length() && (s.charAt(i)=='e'||s.charAt(i)=='E')){
                i++; if(i<s.length()&&(s.charAt(i)=='+'||s.charAt(i)=='-')) i++;
                int e=i;while(digit())i++;
                if(i==e) throw fail(Code.SYNTAX);
                if(i-e>4) throw fail(Code.LIMIT);
            }
            BigDecimal x;
            try {x=new BigDecimal(s.substring(start,i));} catch(NumberFormatException e){throw fail(Code.SYNTAX);}
            if(Math.abs((long)x.scale())>1024) throw fail(Code.LIMIT);
            if(x.scale()<0) return new Value(x.unscaledValue().multiply(BigInteger.TEN.pow(-x.scale())),BigInteger.ONE);
            return new Value(x.unscaledValue(),BigInteger.TEN.pow(x.scale()));
        }
    }
}
