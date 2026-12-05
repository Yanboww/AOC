package AOC2026;
import java.util.*;
import java.io.*;

public class Day05 {
    public static void main(String[] args){
        System.out.println(microwave("inputs/input.txt",1));
        System.out.println(microwave("inputs/input.txt",2));
    }   
    
    public static int microwave(String f, int part){
        ArrayList<String> buttons = new ArrayList<>();

        try{
            Scanner s = new Scanner(new File(f));

            while(s.hasNext()) buttons.add(s.next());

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return sumPossible3(buttons);
        return sumPossible(buttons);
    }

    public static int sumPossible3(ArrayList<String> buttons){
        int n = buttons.size();
        HashSet<Integer> possible = new HashSet<>();

        for(int i = -1; i < n; i++){
            int x = 0;

            if(i >= 0){
                x = evaluate(x,buttons.get(i));
            }

            for(int j = -1; j < n; j++){
                int x2 = x;
                if(j >= 0){
                    x2 = evaluate(x2, buttons.get(j));
                }

                for(int k = -1; k < n; k++){
                    int x3 = x2;
                    if(k >= 0){
                        x3 = evaluate(x3, buttons.get(k));
                    }

                    possible.add(x3);
                }
            }
            
        }

        int res = 0;
        for(int val : possible) res += val;
        return res;
    }

    public static int sumPossible(ArrayList<String> buttons){
        HashSet<Integer> unique = new HashSet<>();

        ArrayDeque<Integer> stack = new ArrayDeque<>();
        stack.push(0); unique.add(0);

        while(!stack.isEmpty()){
            int x = stack.poll();

            for(int i = 0; i < buttons.size(); i++){
                int x2 = evaluate(x,buttons.get(i));

                if(unique.contains(x2) || x2 > 9999) continue;

                unique.add(x2);
                stack.add(x2);
            }
        }

        int res = 0;
        for(int val : unique) res += val;
        return res;
    }

    public static int evaluate(int x, String button){
        if(button.matches("\\[\\/\\d+\\]")){
            x /= Integer.parseInt(button.substring(
                button.indexOf("/")+1,
                button.indexOf("]")
            ));
        } else if(button.matches("\\[\\d+\\]")){
            x = x * 10 + Integer.parseInt(
                button.substring(
                    button.indexOf("[")+1,
                    button.indexOf("]")
                )
            );
        } else if(button.matches("\\[\\*\\d+\\]")){
            x *= Integer.parseInt(button.substring(
                button.indexOf("*")+1,
                button.indexOf("]")
            ));
        } else if(button.matches(("\\[\\d+->\\d+\\]"))){
            String xString = Integer.toString(x);
            String o = button.substring(button.indexOf("[")+1,button.indexOf("-"));
            String r = button.substring(button.indexOf(">")+1,button.indexOf("]"));
            xString = xString.replace(o, r);
            x = Integer.parseInt(xString);
        } else if(button.equals("[oct]")){
            x = Integer.parseInt(Integer.toOctalString(x));
        } else if(button.equals("[bksp]")){
            x /= 10;
        } else System.out.println("You are cooked!!!! " + button);

        return x;
    }
}
