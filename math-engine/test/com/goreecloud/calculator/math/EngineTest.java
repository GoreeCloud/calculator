package com.goreecloud.calculator.math;
import java.math.*;
import java.util.Random;
public final class EngineTest {
    private static int count;
    private static void eq(String a,String b) { count++; if(!a.equals(b))throw new AssertionError(a+" != "+b); }
    private static void check(String expr,String answer){eq(MathEngine.evaluate(expr).exact(),answer);}
    private static void rejects(String expr,MathEngine.Code code){
        count++;
        try{MathEngine.evaluate(expr);throw new AssertionError("accepted invalid input");}
        catch(MathEngine.Failure e){if(e.code!=code)throw new AssertionError(e.code+" != "+code);}
    }
    public static void main(String[] args){
        check("0.1+0.2","3/10");check("2+3*4","14");check("(2+3)*4","20");
        check("-2^2","-4");check("2^3^2","512");check("2^-3","1/8");
        check("1/3+2/3","1");check("1e-3","1/1000");check("1.2e3","1200");
        check("50%","1/2");check("200*15%","30");check("200+10%","2001/10");
        check("2×3÷4","3/2");check("−2+3","1");check("5−2","3");check("1--2","3");
        check("0/7","0");check("(-2)^3","-8");check("2.0","2");
        eq(MathEngine.evaluate("1/3").decimal(4,RoundingMode.HALF_EVEN),"0.3333");
        eq(MathEngine.evaluate("2.5").decimal(0,RoundingMode.HALF_EVEN),"2");
        count++; try {MathEngine.evaluate("1/3").decimal(2,RoundingMode.UNNECESSARY);throw new AssertionError("rounded unexpectedly");}catch(MathEngine.Failure e){if(e.code!=MathEngine.Code.DOMAIN)throw e;}
        rejects("1/0",MathEngine.Code.DIVISION_BY_ZERO);rejects("0^-1",MathEngine.Code.DIVISION_BY_ZERO);
        rejects("0^0",MathEngine.Code.DOMAIN);rejects("2^0.5",MathEngine.Code.DOMAIN);
        rejects("2^1025",MathEngine.Code.LIMIT);rejects("1e9999",MathEngine.Code.LIMIT);
        rejects("1e+",MathEngine.Code.SYNTAX);rejects("2(3)",MathEngine.Code.SYNTAX);
        rejects("NaN",MathEngine.Code.SYNTAX);rejects("1;foo()",MathEngine.Code.SYNTAX);
        rejects("(".repeat(60)+"1"+")".repeat(60),MathEngine.Code.LIMIT);
        rejects("1".repeat(513),MathEngine.Code.LIMIT);rejects(" ".repeat(4097),MathEngine.Code.LIMIT);
        rejects("1+".repeat(600)+"1",MathEngine.Code.LIMIT);
        count++;try{MathEngine.evaluate("1+2",()->true);throw new AssertionError("cancel");}catch(MathEngine.Failure e){if(e.code!=MathEngine.Code.CANCELLED)throw e;}
        Random r=new Random(78123);
        for(int k=0;k<2000;k++){
            long a=r.nextInt(20001)-10000,b=r.nextInt(20001)-10000,c=r.nextInt(99)+1;
            check("("+a+"+"+b+")*"+c,Long.toString((a+b)*c));
            check("("+a+"/"+c+")*"+c,Long.toString(a));
            check("("+a+"-"+b+")",Long.toString(a-b));
        }
        for(int k=0;k<1000;k++){
            String alphabet="0123456789+-*/^%.()xyz";
            StringBuilder s=new StringBuilder();
            for(int j=0;j<1+r.nextInt(35);j++)s.append(alphabet.charAt(r.nextInt(alphabet.length())));
            try{MathEngine.evaluate(s.toString());}catch(MathEngine.Failure expected){}
            count++;
        }
        System.out.println("PASS "+count+" assertions/cases");
    }
}
