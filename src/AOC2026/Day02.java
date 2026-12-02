package AOC2026;
import java.util.*;
import java.io.*;

public class Day02 {
    public static void main(){
        System.out.println(path("inputs/input.txt",1));
        System.out.println(path("inputs/input.txt",2));
    }

    public static long path(String f, int part){
        String program;

        try{
            Scanner s = new Scanner(new File(f));
            program = s.nextLine();
            s.close();
        } catch(FileNotFoundException e) {
            System.out.println("File not found");
            return -1;
        }

        if(part == 1) return findDist(program);
        return findDistMax(program);
    }

    public static long findDist(String program){
        String path = "roygbv";

        int dist = 0;
        int pos = 0;

        for(int i = 0; i < program.length(); i++){
            char c = program.charAt(i);

            int nextPos = path.indexOf(c);
            
            if(nextPos > pos) dist += nextPos - pos;
            else dist += nextPos + (path.length()-pos);

            pos = nextPos;
        }

        return dist;
    }

    public static long findDistMax(String program){
        String path = "roygbv";

        HashMap<Integer,Integer> freq = new HashMap<>();
        for(int i = 0; i < program.length(); i++){
            int pos = path.indexOf(program.charAt(i));
            freq.put(pos,freq.getOrDefault(pos,0)+1);
        }

        
        int dist = 0;
        int pos = 0;

        for(int i = 0; i < program.length(); i++){
            int maxDist = 0;
            int nextPos = 0;

            for(int j = 0; j < 6; j++){
                if(freq.getOrDefault(j,0) <= 0) continue;

                int curDist;
                if(j > pos) curDist = j - pos;
                else curDist = j + (path.length()-pos);

                if(curDist > maxDist){
                    maxDist = curDist;
                    nextPos = j;
                }
            }

            dist += maxDist;
            pos = nextPos;
            freq.put(nextPos, freq.get(nextPos)-1);
        }

        return dist;
    }
}
