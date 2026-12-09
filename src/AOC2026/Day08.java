package AOC2026;
import java.util.*;
import java.io.*;

public class Day08 {
    public static void main(String[] args){
        System.out.println(password("inputs/input.txt",1));
        System.out.println(password("inputs/input.txt",2));
    }   
    
    public static String password(String f, int part){
        String seed = "";
        int start = 0 , len = 0;
        try{
            Scanner s = new Scanner(new File(f));
            
            seed = s.nextLine();
            seed = seed.substring(seed.indexOf(":")+2);

            String startLine = s.nextLine();
            start = Integer.parseInt(startLine.substring(startLine.indexOf(":")+2));

            String lenLine = s.nextLine();
            len = Integer.parseInt(lenLine.substring(lenLine.indexOf(":")+2));

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return findPass2(seed,start,len);
        return findPass2(seed, start+100_000_000_000_000L, len);
    }

    public static String findPass(String seed, int s, int l){
        StringBuilder pass = new StringBuilder(seed);

        int step = 1;
        while(pass.length() < s + l){   
            StringBuilder add = new StringBuilder(pass.substring(step-1,2*step-1));
            pass.append(add.reverse());
            step++;
        }

        return pass.substring(s-1,s+l-1);
    }

    public static String findPass2(String seed, long start, int len){
        StringBuilder pass = new StringBuilder();

        for(long i = start-1; i < start+len-1; i++){
            pass.append(decode(seed,i));
        }

        return pass.toString();
    }

    public static char decode(String seed, long i){
        if(i < seed.length()) return seed.charAt((int)i);

        i = i - seed.length() + 1;
        //n^2 + n - 2i = 0 
        long n = (long) Math.ceil((-1L + Math.sqrt(1L + 4L * 2L * i)) / 2L);
        
        return decode(seed, n*(n+1)/2 - i + n - 1);
    }
}
