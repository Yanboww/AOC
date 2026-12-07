package AOC2026;
import java.util.*;
import java.io.*;
import com.microsoft.z3.*;

public class Day07 {
    public static void main(String[] args){
        System.out.println(shovel("inputs/input.txt",1));
        System.out.println(shovel("inputs/input.txt",2));
    }   
    
    public static String shovel(String f, int part){
        HashMap<String, int[]> pos = new HashMap<>();
        HashMap<String,String[]> undefined = new HashMap<>();
        HashMap<String,ArrayList<String[]>> all = new HashMap<>();
        try{
            Scanner s = new Scanner(new File(f));

            while(s.hasNextLine()){
                String line = s.nextLine();
                String mark = line.substring(0,line.indexOf(" "));
                
                if(line.contains("at")){
                    int i = line.indexOf(",");
                    int x = Integer.parseInt(line.substring(line.indexOf("at")+3, i));
                    int y = Integer.parseInt(line.substring(i+1));
                    pos.put(mark, new int[]{x,y});
                } else undefined.put(mark,line.split(" "));

                if(!all.containsKey(mark)) all.put(mark,new ArrayList<>());
                all.get(mark).add(line.split(" "));
            }

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return findMarked(pos,undefined,"SHOVEL");
        return findX(pos,all);
    }

    public static String findMarked(HashMap<String,int[]> pos, HashMap<String,String[]> steps, String goal){
        while(!pos.containsKey(goal)){
            for(String[] step : steps.values()){
                if(pos.containsKey(step[0])) continue;

                if(step[2].equals("between")){
                    if(pos.containsKey(step[3]) && pos.containsKey(step[5])){
                        int x = (pos.get(step[3])[0]+pos.get(step[5])[0])/2;
                        int y = (pos.get(step[3])[1]+pos.get(step[5])[1])/2;
                        pos.put(step[0], new int[]{x,y});
                    }
                } else{
                    if(pos.containsKey(step[4])){
                        int[] offset = Arrays.stream(step[2].split(",")).mapToInt(Integer::parseInt).toArray();
                        int[] base = pos.get(step[4]);
                        pos.put(step[0], new int[]{base[0]+offset[0],base[1]+offset[1]});
                    }
                }
            }
        }

        return pos.get(goal)[0] + ", " + pos.get(goal)[1];
    }

    @SuppressWarnings("unchecked")
    public static String findX(HashMap<String,int[]> pos, HashMap<String,ArrayList<String[]>> steps){
        try(Context ctx = new Context()){

            Solver solver = ctx.mkSolver();

            HashMap<String, RealExpr[]> expr = new HashMap<>();
            LinkedList<String> queue = new LinkedList<>();
            HashSet<String> constrained = new HashSet<>();
            queue.offer("X"); constrained.add("X");

            while(!queue.isEmpty()){
                for(String[] step : steps.get(queue.poll())){
                    RealExpr[] cur = expr.getOrDefault(step[0], new RealExpr[]{ctx.mkRealConst(step[0]+"_x"),ctx.mkRealConst(step[0]+"_y")});
                    expr.put(step[0], cur);
    
                    //System.out.println(Arrays.toString(step));
    
                    if(pos.containsKey(step[0])){
                        solver.add(ctx.mkEq(cur[0], ctx.mkReal(pos.get(step[0])[0])));
                        solver.add(ctx.mkEq(cur[1], ctx.mkReal(pos.get(step[0])[1])));

                        for(String mark : steps.keySet()){
                            if(!constrained.contains(mark)){
                                for(String[] c : steps.get(mark)){
                                    if(contains(c,step[0])){
                                        constrained.add(mark);
                                        queue.offer(mark);
                                        break;
                                    }
                                }
                            }
                        }
                    } 
                    if(step.length == 6){
                        RealExpr[] b1 = expr.getOrDefault(step[3], new RealExpr[]{ctx.mkRealConst(step[3]+"_x"),ctx.mkRealConst(step[3]+"_y")});
                        RealExpr[] b2 = expr.getOrDefault(step[5], new RealExpr[]{ctx.mkRealConst(step[5]+"_x"),ctx.mkRealConst(step[5]+"_y")});
                        expr.put(step[3], b1); expr.put(step[5], b2);
    
                        ArithExpr<RealSort> leftX = ctx.mkMul(ctx.mkReal(2), cur[0]);
                        ArithExpr<RealSort> rightX = ctx.mkAdd(b1[0],b2[0]);
                        solver.add(ctx.mkEq(leftX, rightX));
    
                        ArithExpr<RealSort> leftY = ctx.mkMul(ctx.mkReal(2), cur[1]);
                        ArithExpr<RealSort> rightY = ctx.mkAdd(b1[1],b2[1]);
                        solver.add(ctx.mkEq(leftY, rightY));
    
                        for(String mark : steps.keySet()){
                            if(!constrained.contains(mark)){
                                for(String[] c : steps.get(mark)){
                                    if(contains(c,step[3]) || contains(c,step[5]) || contains(c,step[0])){
                                        constrained.add(mark);
                                        queue.offer(mark);
                                        break;
                                    }
                                }
                            }
                        }
                    }  else if(step.length == 5){
                        RealExpr[] b1 = expr.getOrDefault(step[4], new RealExpr[]{ctx.mkRealConst(step[4]+"_x"),ctx.mkRealConst(step[4]+"_y")});
                        expr.put(step[4], b1);
    
                        int[] offset = Arrays.stream(step[2].split(",")).mapToInt(Integer::parseInt).toArray();
                        ArithExpr<RealSort> x = ctx.mkAdd(ctx.mkReal(offset[0]),b1[0]);
                        ArithExpr<RealSort> y = ctx.mkAdd(ctx.mkReal(offset[1]),b1[1]);
                        solver.add(ctx.mkEq(cur[0],x));
                        solver.add(ctx.mkEq(cur[1], y));
    
                        for(String mark : steps.keySet()){
                            if(!constrained.contains(mark)){
                                for(String[] c : steps.get(mark)){
                                    if(contains(c,step[4]) || contains(c,step[0])){
                                        constrained.add(mark);
                                        queue.offer(mark);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if(expr.containsKey("X") && solver.check() == Status.SATISFIABLE){
                Model m = solver.getModel();
                return m.eval(expr.get("X")[0], false) + ", " + m.eval(expr.get("X")[1], false);
            } 
        }
        return "💔😿";
    }

    public static boolean contains(String[] c, String mark){
        if(c[0].equals(mark)) return true;

        if(c[2].equals("between")){
            return c[3].equals(mark) || c[5].equals(mark); 
        } else if(c.length == 5){
            return c[4].equals(mark);
        }
        return false;
    }
}
