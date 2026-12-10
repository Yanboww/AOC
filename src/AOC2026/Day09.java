package AOC2026;
import java.util.*;
import java.io.*;

public class Day09 {
    public static void main(String[] args){
        System.out.println(printTime("inputs/input.txt",1));
    }

    public static long printTime(String f, int part){
        ArrayList<char[]> board = new ArrayList<>();

        try{
            Scanner s = new Scanner(new File(f));
            while(s.hasNextLine()){
                board.add(s.nextLine().toCharArray());
            }
            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        int m = board.size(), n = board.get(0).length;
        char[][] result = new char[m][n];
        for(int r = 0; r < m; r++){
            for(int c = 0; c < n; c++) result[r][c] = board.get(r)[c];
        }

        if(part == 1) return evaluateTime(findPrintTime(result));
        return evaluateTime(completeBoard(findPrintTime(result)));
    }

    public static char[][] findPrintTime(char[][] board){
        int[] x = new int[]{-1,1,0,0};
        int[] y = new int[]{0,0,-1,1};

        int m = board.length, n = board[0].length;

        LinkedList<int[]> queue = new LinkedList<>();
        for(int r = 0; r < m; r++){
            for(int c = 0; c < n; c++) queue.add(new int[]{r,c});
        }


        while(!queue.isEmpty()){
            int[] coord = queue.poll();
            int r = coord[0], c = coord[1];

            if(board[r][c] == '.'){
                char up = (r > 0 ? board[r-1][c] : '#');
                char down = (r < m-1 ? board[r+1][c] : '#');
                char left = (c > 0 ? board[r][c-1] : '#');
                char right = (c < n-1 ? board[r][c+1] : '#');

                if(up == 'L' || up == 'J' || up == '-' || up == '#') up = '#';
                else if(up != '.') up = 'o';
                if(down == 'F' || down == '7' || down == '-' || down == '#') down = '#';
                else if(down != '.') down = 'o';
                if(left == '7' || left == 'J' || left == '|' || left == '#') left = '#';
                else if(left != '.') left = 'o';
                if(right == 'L' || right == 'F' || right == '|' || right == '#') right = '#';
                else if(right != '.') right = 'o';

                //🫠
                if(up == '#' && left == '#' || down == 'o' && right == 'o') board[r][c] = 'F';
                else if(up == '#' && right == '#' || down == 'o' && left == 'o') board[r][c] = '7';
                else if(down == '#' && right == '#' || up == 'o' && left == 'o') board[r][c] = 'J';
                else if(down == '#' && left == '#' || up == 'o' && right == 'o') board[r][c] = 'L';
                else if((left == '#' && right == '#') || (up == 'o' && down == 'o')) board[r][c] = '|';
                else if((up == '#' && down == '#') || (left == 'o' && right == 'o')) board[r][c] = '-';

                char cur = board[r][c];
                if(cur != '.'){
                    for(int i = 0; i < 4; i++){
                        int newR = r + x[i], newC = c + y[i];
    
                        if((newR >= 0 && newR < m) && (newC >= 0 && newC < n)){
                            if(board[newR][newC] == '.') queue.offer(new int[]{newR,newC});
                        }
                    }
                }
            }
        }

        return board;
    }

    public static char[][] completeBoard(char[][] board){
        return board;
    }

    public static long evaluateTime(char[][] board){
        HashMap<Character,Integer> dict = new HashMap<>();
        dict.put('|', 2); dict.put('-', 3); dict.put('F', 5);
        dict.put('7', 7); dict.put('L', 11); dict.put('J', 13);

        long res = 0;

        for(int r = 0; r < board.length; r++){
            for(int c = 0; c < board[0].length; c++){
                res += (1 + r + c * 1000) * dict.getOrDefault(board[r][c],0);
            }
        }

        return res;
    }
}
