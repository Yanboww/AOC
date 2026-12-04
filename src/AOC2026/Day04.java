package AOC2026;
import java.util.*;
import java.io.*;

public class Day04 {
    public static void main(String[] args){
        System.out.println(reprint("inputs/input.txt",1));
        System.out.println(reprint("inputs/input.txt",2));
    }

    public static int reprint(String f, int part){
        ArrayList<String> barcodes = new ArrayList<>();

        try{
            Scanner s = new Scanner(new File(f));

            while(s.hasNextLine()){
                barcodes.add(s.nextLine());
            }
            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return minCost(barcodes);
        return minCost(concat(barcodes));
    }

    public static ArrayList<String> concat(ArrayList<String> b){
        StringBuilder sb = new StringBuilder();
        
        for(String code : b){
            sb.append(code);
        }

        b.clear();
        b.add(sb.toString());
        return b;
    }

    public static int minCost(ArrayList<String> b){
        int res = 0;

        for(String code : b){
            StringBuilder candidate = new StringBuilder();
            char[] replacement = new char[code.length()];
            Arrays.fill(replacement, '?');
            

            for(int i = 0; i < code.length(); i++){
                candidate.append(code.charAt(i));
                boolean valid = true;

                for(int j1 = i+1, j2 = 0; j1 < code.length(); j1++){
                    if(code.charAt(j1) != candidate.charAt(j2) && code.charAt(j1) != '?'){
                        if(candidate.charAt(j2) == '?' && (replacement[j2] == '?' || replacement[j2] == code.charAt(j1))){
                            replacement[j2] = code.charAt(j1);
                        } else valid = false;
                    }

                    j2 = (j2+1) % candidate.length();
                }

                if(valid){
                    res += candidate.length();
                    break;
                }
                Arrays.fill(replacement, '?');
            }
        }

        return res;
    }
}
