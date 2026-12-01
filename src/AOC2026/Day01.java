package AOC2026;
import java.util.*;
import java.io.*;

public class Day01 {
    public static void main(){
        System.out.println(common("inputs/input.txt", 1));
        System.out.println(common("inputs/input.txt",2));
    }

    public static long common(String fileName, int part){
        HashMap<Integer,Integer> freq = new HashMap<>();

        try{
            Scanner s = new Scanner(new File(fileName));

            while(s.hasNextLine()){
                int id = s.nextInt();
                freq.put(id, freq.getOrDefault(id, 0)+1);
            }

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not ofund");
        }
        
        if(part == 1) return most(freq);
        return least(freq);
    }

    public static long most(HashMap<Integer,Integer> freq){
        int id1 = -1, id2 = -1, id3 = -1;


        for(int key : freq.keySet()){

            if(freq.get(key) > freq.getOrDefault(id1, 0)){
                id3 = id2;
                id2 = id1;
                id1 = key;
            } else if(freq.get(key) > freq.getOrDefault(id2, 0)){
                id3 = id2;
                id2 = key;
            } else if(freq.get(key) > freq.getOrDefault(id3, 0)){
                id3 = key;
            }
        }
        return (long)id1 * (long)id2 * (long)id3;
    }

    public static long least(HashMap<Integer,Integer> freq){
        int id1 = Integer.MAX_VALUE, id2 = Integer.MAX_VALUE, id3 = Integer.MAX_VALUE;


        for(int key : freq.keySet()){

            if(freq.get(key) < freq.getOrDefault(id1, Integer.MAX_VALUE)){
                id3 = id2;
                id2 = id1;
                id1 = key;
            } else if(freq.get(key) < freq.getOrDefault(id2, Integer.MAX_VALUE)){
                id3 = id2;
                id2 = key;
            } else if(freq.get(key) < freq.getOrDefault(id3, Integer.MAX_VALUE)){
                id3 = key;
            }
        }
        return (long)id1 * (long)id2 * (long)id3;
    }
}
