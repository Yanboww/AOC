package AOC2026;
import java.util.*;
import java.io.*;

public class Day03 {
    public static void main(String[] args){
        System.out.println(count("inputs/input.txt",1));
        System.out.println(count("inputs/input.txt",2));
    }

    public static int count(String fileName, int part){
        HashMap<Integer,ArrayList<Integer>> trees = new HashMap<>();

        try{
            Scanner s = new Scanner(new File(fileName));

            int r = 0;
            while(s.hasNextLine()){
                String line = s.nextLine();

                for(int i = 0; i < line.length(); i++){
                    if(line.charAt(i) == '#'){
                        
                        if(!trees.containsKey(r)) trees.put(r, new ArrayList<>());
                        trees.get(r).add(i);
                    }
                }

                r++;
            }

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return countSquares(trees);
        return countSquaresAll(trees);
    }

    public static int countSquares(HashMap<Integer,ArrayList<Integer>> trees){
        int res = 0;

        for(int r = 0; r < 141; r++){
            if(!trees.containsKey(r)) continue;

            ArrayList<Integer> rw = trees.get(r);
            for(int c1 = 0; c1 < rw.size()-1; c1++){
               for(int c2 = c1+1; c2 < rw.size(); c2++){
                    int cpos1 = rw.get(c1), cpos2 = rw.get(c2);

                    int len = cpos2 - cpos1;


                    if(trees.containsKey(r+len) &&
                        trees.get(r+len).contains(cpos1) && 
                        trees.get(r+len).contains(cpos2)
                    ){
                        res++;
                    }
               }
            }
        }

        return res;
    }

    public static int countSquaresAll(HashMap<Integer,ArrayList<Integer>> trees){
        int res = countSquares(trees);

        for(int r1 = 0; r1 < 141; r1++){
            if(!trees.containsKey(r1)) continue;
            ArrayList<Integer> rw1 = trees.get(r1);
            for(int c1 = 0; c1 < rw1.size(); c1++){

                for(int r2 = r1+1; r2 < 141; r2++){
                    if(!trees.containsKey(r2)) continue;
                    ArrayList<Integer> rw2 = trees.get(r2);
                    for(int c2 = 0; c2 < rw2.size(); c2++){
                        int cpos1 = rw1.get(c1), cpos2 = rw2.get(c2);
                        if(cpos1 >= cpos2) continue;

                        int distR = r2-r1;
                        int distC = cpos2-cpos1;

                        if(
                            trees.containsKey(r1+distC) && 
                            trees.get(r1+distC).contains(cpos1-distR) &&
                            trees.containsKey(r2+distC) &&
                            trees.get(r2+distC).contains(cpos2-distR)
                        ) res++;
                    }
                }

            }
        }

        return res;
    }
}
