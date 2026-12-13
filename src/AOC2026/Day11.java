package AOC2026;
import java.util.*;
import java.io.*;

public class Day11 {
    public static void main(String[] args){
        System.out.println(findPI("inputs/input.txt",1));
        System.out.println(findPI("inputs/input.txt",2));
    }
    
    public static Long findPI(String f, int part){
        ArrayList<String> instructions = new ArrayList<>();

        try{
            Scanner s = new Scanner(new File(f));

            while(s.hasNextLine()) instructions.add(s.nextLine());

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return evaluateProgram(instructions, 2026L);
        return countValid(instructions);
    }

    public static Long evaluateProgram(ArrayList<String> instructions, Long acc){

        for(String instr: instructions){
            String[] key = instr.split("\\s");

            Long temp;
            if(key[3].equals("+")){
                temp = acc + Long.parseLong(key[4]);
            } else{
                temp = Long.parseLong(key[2]) - acc;
            }

            if(instr.contains("if")){
                Long Y = Long.parseLong(key[8]);

                if(
                    (key[7].equals("<") && acc < Y) ||
                    (key[7].equals(">") && acc > Y)
                ){
                    acc = temp;
                }
            } else acc = temp;
            
        }

        return acc;
    }

    public static long countValid(ArrayList<String> instructions){
        ArrayList<long[]> ranges = new ArrayList<>();
        ranges.add(new long[]{2026,2026});

        for(int i = instructions.size()-1; i >= 0; i--){
            String instr = instructions.get(i);
            String[] key = instr.split("\\s");

            if(instr.contains("if")){
                ArrayList<long[]> temp = new ArrayList<>();
                long val = Long.parseLong(key[8]);
                if(key[7].equals("<")){
                    for(int j = 0; j < ranges.size(); j++){
                        long[] range = ranges.get(j);
                        long[] dupe = Arrays.copyOf(range, 2);

                        range[0] = Math.max(range[0],val);
                        if(range[1] >= range[0]) temp.add(range);

                        genCandidate(dupe, key);
                        dupe[1] = Math.min(dupe[1],val-1);
                        if(dupe[1] >= dupe[0]) temp.add(dupe);
                    }
                } else{
                    for(int j = 0; j < ranges.size(); j++){
                        long[] range = ranges.get(j);
                        long[] dupe = Arrays.copyOf(range, 2);

                        range[1] = Math.min(range[1],val);
                        if(range[1] >= range[0]) temp.add(range);

                        genCandidate(dupe, key);
                        dupe[0] = Math.max(dupe[0],val+1);
                        if(dupe[1] >= dupe[0]) temp.add(dupe);
                    }
                }
                ranges = temp;

            } else{
                for(int j = 0; j < ranges.size(); j++){
                    genCandidate(ranges.get(j), key);
                }
            }

            ranges = merge(ranges);
        }

        long res = 0;
        for(long[] range : ranges) res += range[1] - range[0] + 1;
        return res;
    }

    public static ArrayList<long[]> merge(ArrayList<long[]> ranges){
        if(ranges.isEmpty()) return ranges;

        Collections.sort(ranges,(a,b)->(cmp(a[0],b[0])));

        ArrayList<long[]> merged = new ArrayList<>();

        long[] cur = ranges.get(0);
        for(int i = 1; i < ranges.size(); i++){
            long[] range = ranges.get(i);

            if(range[0] < cur[1] || range[0] - cur[1] <= 1){
                cur[1] = Math.max(range[1],cur[1]);
            } else{
                merged.add(cur);
                cur = range;
            }
        }
        merged.add(cur);

        return merged;
    }

    public static int cmp(long a, long b){
        if(a > b) return 1;
        else if(a == b) return 0;
        return -1;
    }

    public static void genCandidate(long[] range, String[] key){
        if(key[3].equals("+")){
            long val = Long.parseLong(key[4]);
            range[0] -= val;
            range[1] -= val;

        } else{

            long val = Long.parseLong(key[2]);
            long r = val - range[0];
            long l = val - range[1];
            range[0] = l; range[1] = r;
        }
    }
}
