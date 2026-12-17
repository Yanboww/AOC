package AOC2026;
import java.util.*;
import java.io.*;

public class Day12 {
    public static int[] x = {-1,1,0,0};
    public static int[] y = {0,0,-1,1};
    public static void main(String[] args){
        System.out.println(findPath("inputs/input.txt"));
    }

    public static long findPath(String f){
        HashMap<Character, char[][][]> dict = new HashMap<>();

        try{
            Scanner s = new Scanner(new File(f));

            while(s.hasNextLine()){
                String room = s.nextLine();
                char roomc = room.charAt(room.indexOf("\"")+1);
                s.nextLine();

                ArrayList<String> board1 = new ArrayList<>();
                String line = s.nextLine();
                while(!line.isEmpty()){
                    board1.add(line);
                    line = s.nextLine();
                }

                ArrayList<String> board2 = new ArrayList<>();
                line = s.nextLine();
                while(!line.isEmpty()){
                    board2.add(line);
                    if(s.hasNextLine()) line = s.nextLine();
                    else break;
                }
                if(s.hasNextLine()) s.nextLine();

                char[][][] boards = new char[2][board1.size()][];
                for(int i = 0; i < 2; i++){
                    for(int r = 0; r < board1.size(); r++){
                        boards[i][r] = (i == 0 ? board1.get(r).toCharArray() : board2.get(r).toCharArray()); 
                    }
                }
                dict.put(roomc,boards);
            }

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        return findShortedPath(dict);
    }

    public static long findShortedPath(HashMap<Character, char[][][]> dict){
        //long[i][j][k] -> depth i, dir j to dir k
        //0 = up, 1 = down, 2 = left, 3 = right
        HashMap<Character,long[][][]> memo = new HashMap<>();
        for(char room : dict.keySet()){
            memo.put(room, new long[10][4][4]);

            for(int i = 0; i < 4; i++){
                mundane(i,room,dict,memo);
            }
        }
        
        return expand(dict,memo,'T',0, 2,3);
    }

    public static void mundane(int startDir, char room, HashMap<Character,char[][][]> maps, HashMap<Character,long[][][]> memo){
        char[][] map = maps.get(room)[1];
        int m = map.length, n = map[0].length;
        boolean[][] visited = new boolean[m][n];

        HashMap<Integer,int[]> goals = new HashMap<>();
        for(int i = 0; i < 4; i++){
            if(i != startDir) goals.put(i, dirPair(maps, i));
        }

        //dist,r,c
        LinkedList<long[]> djk = new LinkedList<>();
        int[] init = dirPair(maps, startDir);
        djk.offer(new long[]{0,init[0],init[1]});

        while(!djk.isEmpty()){
            long[] cur = djk.poll();
            int r = (int)cur[1], c = (int)cur[2];
            if(visited[r][c]) continue;
            visited[r][c] = true;

            for(int goal : goals.keySet()){
                if(r == goals.get(goal)[0] && c == goals.get(goal)[1]){
                    memo.get(room)[9][startDir][goal] = cur[0];
                    break;
                }
            }

            for(int i = 0; i < 4; i++){
                int newR = r + x[i], newC = c + y[i];
                if(newR >= 0 && newR < m && newC >= 0 && newC < n && map[newR][newC] == '.'){
                    djk.offer(new long[]{cur[0]+1,newR,newC});
                }
            }
        }

        for(int i = 0; i < 4; i++){
            if(memo.get(room)[9][startDir][i] == 0){
                memo.get(room)[9][startDir][i] = -1;
            }
        }
    }

    public static long expand(
        HashMap<Character,char[][][]> maps, 
        HashMap<Character,long[][][]> memo, 
        char room, 
        int depth,
        int dirFrom,
        int dirTo
    ){
        long dist = memo.get(room)[depth][dirFrom][dirTo];
        if(dist != 0) return dist;
        int m = maps.get(room)[0].length, n = maps.get(room)[0][0].length;
        boolean[][][] visited = new boolean[m][n][4];

        //dist,r,c,dirFrom
        PriorityQueue<long[]> djk = new PriorityQueue<>((a,b) -> (cmp(a[0],b[0])));
        int[] init = dirPair(maps, dirFrom);
        djk.offer(new long[]{0,init[0],init[1],dirFrom});

        int[] goal = dirPair(maps, dirTo);
        long min = -1;

        while(!djk.isEmpty()){
            long[] cur = djk.poll();
            int r = (int)cur[1], c = (int)cur[2];

            char curRoom = maps.get(room)[0][r][c];
            int curDirFrom = (int)cur[3];
            if(visited[r][c][curDirFrom]) continue;
            visited[r][c][curDirFrom] = true;

            if(goal[0] == r && goal[1] == c){
                dist = expand(maps, memo, curRoom, depth+1, curDirFrom, dirTo);
                
                if(dist != -1){
                    if(min == -1) min = cur[0] + dist;
                    else min = Math.min(min,cur[0]+dist);
                }
            }

            for(int i = 0; i < 4; i++){
                if(i == curDirFrom) continue;

                int newR = r + x[i], newC = c + y[i];
                if(newR >= 0 && newR < m && newC >= 0 && newC < n && !visited[newR][newC][i^1]){
                    dist = expand(maps, memo, curRoom, depth+1, curDirFrom, i);
                    //0 ^ 1 -> 1, 1 ^ 1 = 0
                    // 2 ^ 1 -> 3, 3 ^ 1 = 2
                    //worked out pretty well
                    if(dist == -1) continue;
                    djk.offer(new long[]{cur[0]+dist+1,newR,newC,i^1});
                }
            }
        }

        memo.get(room)[depth][dirFrom][dirTo] = min;
        return memo.get(room)[depth][dirFrom][dirTo];
    }

    public static int[] dirPair(HashMap<Character,char[][][]> maps, int dir){
        int[] coordinate;

        int m = maps.get('T')[0].length, n = maps.get('T')[0][0].length;
        
        if(dir == 0) coordinate = new int[]{0,n/2};
        else if(dir == 1) coordinate = new int[]{m-1,n/2};
        else if(dir == 2) coordinate = new int[]{m/2,0};
        else coordinate = new int[]{m/2,n-1};

        return coordinate;
    }

    public static int cmp(long a, long b){
        if(a > b) return 1;
        else if(a == b) return 0;
        else return -1;
    }
}
