package com.sketchbook.oss;

import java.util.*;

/** Tiny closed arithmetic language. No reflection, loops, I/O or callbacks from source. */
public final class InkScore {
    public static final String HEADER="ink/1\n";
    public static final String SHAPES="line arc oval box tri sail shard leaf wave coil star spark crescent chevron diamond fan rail arch droplet lightning hook hex dot hatch link linear radial sweep";
    public static final class Knob {
        public final String name;
        public final float value,low,high;
        public final int row;
        Knob(String[] a,int i) {
            name=a[1];row=i;
            value=number(a[2]);low=number(a[3]);high=number(a[4]);
            check(low<high && low<=value && high>=value,"Check knob limits");
        }
    }
    public interface Target { void draw(String shape,float[] values); }
    private interface Term { float eval(float[] v); }
    private static void check(boolean ok,String message){ if(!ok)throw new IllegalArgumentException(message); }
    private static float number(String s){
        float x=Float.parseFloat(s);
        check(Math.abs(x)<=10000,"Use a number between -10000 and 10000");return x;
    }
    private static float bound(float x){return Float.isNaN(x)?0:Math.min(1000000f,Math.max(-1000000f,x));}
    private static final class Parser {
        final String text;final Map<String,Float> knobs;int i=0,terms=0;
        Parser(String s,Map<String,Float> vars){text=s;knobs=vars;}
        boolean eat(char c){if(i<text.length()&&text.charAt(i)==c){i++;return true;}return false;}
        Term parse(){
            Term a=sum();check(i==text.length(),"Unexpected character in "+text);return a;
        }
        Term sum(){
            Term result=product();
            while(true){Term a=result;
                if(eat('+')){Term b=product();result=v->a.eval(v)+b.eval(v);}
                else if(eat('-')){Term b=product();result=v->a.eval(v)-b.eval(v);}
                else return result;
            }
        }
        Term product(){
            Term result=atom();
            while(true){Term a=result;
                if(eat('*')){Term b=atom();result=v->bound(a.eval(v)*b.eval(v));}
                else if(eat('/')){Term b=atom();result=v->{float d=b.eval(v);return d==0?0:bound(a.eval(v)/d);};}
                else return result;
            }
        }
        Term atom(){
            check(++terms<=40 && i<text.length(),"Incomplete or complex expression");
            if(eat('-')){Term a=atom();return v->-a.eval(v);}
            if(eat('(')){Term a=sum();check(eat(')'),"Missing )");return a;}
            int start=i;
            while(i<text.length() && (Character.isDigit(text.charAt(i))||text.charAt(i)=='.'))i++;
            if(start<i){float n=number(text.substring(start,i));return v->n;}
            while(i<text.length() && (Character.isLetterOrDigit(text.charAt(i))||text.charAt(i)=='_'))i++;
            String id=text.substring(start,i);
            if(eat('(')){
                Term a=sum();check(eat(')'),"Missing )");
                switch(id){
                    case "sin":return v->(float)Math.sin(a.eval(v));
                    case "cos":return v->(float)Math.cos(a.eval(v));
                    case "abs":return v->Math.abs(a.eval(v));
                    case "floor":return v->(float)Math.floor(a.eval(v));
                    case "frac":return v->{float n=a.eval(v);return n-(float)Math.floor(n);};
                    case "rand":return v->{double n=Math.sin(a.eval(v)*12.9898+78.233)*43758.5453;return (float)(n-Math.floor(n));};
                    default:throw new IllegalArgumentException("Unknown function "+id);
                }
            }
            int pos="tipukq".indexOf(id);
            if(id.length()==1 && pos>=0)return v->v[pos];
            check(knobs.containsKey(id),"Unknown name "+id);float n=knobs.get(id);return v->n;
        }
    }
    private static final class Mark {
        String type;Term[] args;
    }
    private final List<Mark> marks=new ArrayList<>();
    public final ArrayList<Knob> knobs=new ArrayList<>();
    public final boolean paper;
    public InkScore(String text,boolean paper){
        this.paper=paper;
        check(text.length()<=4096,"Limit is 4096 characters");
        String[] rows=text.split("\n");
        Map<String,Float> vars=new HashMap<>();
        for(int i=0;i<rows.length;i++){
            String line=rows[i].trim();
            if(line.isEmpty()||line.startsWith("#"))continue;
            try{
                String[] a=line.split("\\s+");
                if(a[0].equals("knob")){
                    check(a.length==5 && knobs.size()<24,"knob name value minimum maximum");
                    Knob k=new Knob(a,i);
                    check(k.name.matches("[A-Za-z][A-Za-z_0-9]{1,22}") && !vars.containsKey(k.name),"Use a unique knob name, 2–23 letters");
                    knobs.add(k);vars.put(k.name,k.value);continue;
                }
                check(marks.size()<24,"Up to 24 shapes");
                check((" "+SHAPES+" ").contains(" "+a[0]+" "),"Unknown shape "+a[0]);
                check(paper || !Arrays.asList("linear","radial","sweep").contains(a[0]),"Gradient commands need paper mode");
                check(a.length>=9 && a.length<=11,"Expected shape x y width height angle weight hue alpha [copies] [light]");
                Mark m=new Mark();m.type=a[0];m.args=new Term[a.length-1];
                for(int j=1;j<a.length;j++)m.args[j-1]=new Parser(a[j],vars).parse();
                marks.add(m);
            }catch(IllegalArgumentException e){throw new IllegalArgumentException("Line "+(i+1)+" · "+e.getMessage());}
        }
        check(!marks.isEmpty(),"Add a shape to begin");
    }
    public static final class Frame {
        final float[] vars=new float[6],args=new float[10];
    }
    public void play(Frame f,float time,float index,float pressure,float progress,Target target){
        float[] v=f.vars,a=f.args;
        v[0]=time;v[1]=index;v[2]=pressure;v[3]=progress;
        int remaining=paper?512:128;
        for(int n=0;n<marks.size();n++){
            Mark m=marks.get(n);Term[] x=m.args;
            v[4]=v[5]=0;
            int count=x.length>8?Math.min(paper?128:32,Math.max(1,Math.round(x[8].eval(v)))):1;
            for(int k=0;k<count;k++){
                if(remaining--<=0)return;
                v[4]=k;v[5]=count==1?0:2f*k/(count-1)-1;
                for(int j=0;j<8;j++)a[j]=bound(x[j].eval(v));
                a[8]=count;a[9]=x.length>9?bound(x[9].eval(v)):0;
                if(a[7]>0)target.draw(m.type,a);
            }
        }
    }
}
