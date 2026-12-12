package AOC2026;
import java.util.*;
import java.io.*;

public class Day09 {
    static int[] x = new int[]{-1,1,0,0};
    static int[] y = new int[]{0,0,-1,1};
    static HashMap<Character, int[][]> dict;
    static int counter = 0;
    public static void main(String[] args){
        dict = new HashMap<>();
    
        //0 (up) 1 (down) 2(left) 3(right)
        dict.put('F', new int[4][]);
        dict.get('F')[0] = new int[]{0,1,3};
        dict.get('F')[2] = new int[]{1,0,1}; 

        dict.put('J', new int[4][]);
        dict.get('J')[1] = new int[]{0,-1,2};
        dict.get('J')[3] = new int[]{-1,0,0};

        dict.put('L', new int[4][]);
        dict.get('L')[1] = new int[]{0,1,3};
        dict.get('L')[2] = new int[]{-1,0,0};

        dict.put('7', new int[4][]);
        dict.get('7')[3] = new int[]{1,0,1};
        dict.get('7')[0] = new int[]{0,-1,2};

        dict.put('|', new int[4][]);
        dict.get('|')[0] = new int[]{-1,0,0};
        dict.get('|')[1] = new int[]{1,0,1};

        dict.put('-', new int[4][]);
        dict.get('-')[2] = new int[]{0,-1,2};
        dict.get('-')[3] = new int[]{0,1,3};


        System.out.println(printTime("inputs/input.txt",1));
        System.out.println(printTime("inputs/input.txt",2));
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
        board = findPrintTime(board);

        int pathSize = 0;
        int[] init = new int[3]; boolean found = false;
        for(int r = 0; r < board.length; r++){
            for(int c = 0; c < board[0].length; c++){
                if(board[r][c] != '#') pathSize++;
                if(board[r][c] != '.' && board[r][c] != '#' && !found){
                    init[0] = r; init[1] = c;

                    char ch = board[r][c];
                    if(ch == '7' || ch == 'J' || ch == '-')  init[2] = 3;
                    else if(ch == '|' || ch == 'F' || ch == '7') init[2] = 0;
                    else init[2] = 2;
                    found = true;
                }
            }
        }

        HashSet<String> tested = new HashSet<>();
        tested.add(generateHash(init[0], init[1]));
        completeHelper(board, pathSize, init[0], init[1], init[2], init, tested);

        return board;
    }

    public static boolean completeHelper(char[][] board, int expected, int r, int c, int dir, int[] init, HashSet<String> tested){        
        int m = board.length, n = board[0].length;
        counter++; System.out.println(counter);
        
        if(board[r][c] != '.'){
            int[] next = dict.get(board[r][c])[dir];

            if(next == null) return false;

            int newR = r+next[0], newC = c+next[1];
            if(
                (newR >= 0 && newR < m && newC >= 0 && newC < n) &&
                board[newR][newC] != '#' &&
                (board[newR][newC] == '.' || dict.get(board[newR][newC])[next[2]] != null)
            ){
                String hash = generateHash(newR, newC);
                if(!tested.contains(hash)){
                    tested.add(hash);
                    if(completeHelper(board, expected, newR, newC, next[2], init, tested)) return true;
                    tested.remove(hash);
                } else if(newR == init[0] && newC == init[1] && expected == tested.size()) return true;
            }
        } else{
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

            if((down == 'o' || down == '.') && (right == 'o' || right == '.') && up != 'o' && left != 'o'){
                board[r][c] = 'F';
                if(completeHelper(board, expected, r, c, dir, init, tested)) return true;
            }
            if((down == 'o' || down == '.') && (left == 'o' || left == '.') && up != 'o' && right != 'o'){
                board[r][c] = '7';
                if(completeHelper(board, expected, r, c, dir, init, tested)) return true;
            }
            if((up == 'o' || up == '.') && (left == 'o' || left == '.') && down != 'o' && right != 'o'){
                board[r][c] = 'J';
                if(completeHelper(board, expected, r, c, dir, init, tested)) return true;
            }
            if((up == 'o' || up == '.') && (right == 'o' || right == '.') && down != 'o' && left != 'o'){
                board[r][c] = 'L';
                if(completeHelper(board, expected, r, c, dir, init, tested)) return true;
            }
            if((up == 'o' || up == '.') && (down == 'o' || down == '.') && left != 'o' && right != 'o'){
                board[r][c] = '|';
                if(completeHelper(board, expected, r, c, dir, init, tested)) return true;
            }
            if((left == 'o' || left == '.') && (right == 'o' || right == '.') && up != 'o' && down != 'o'){
                board[r][c] = '-';
                if(completeHelper(board, expected, r, c, dir, init, tested)) return true;
            }

            board[r][c] = '.';
        }
        return  false;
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

    public static String generateHash(int r,int c){
        return r + ","+c;
    }
}
