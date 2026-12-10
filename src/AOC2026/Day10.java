package AOC2026;
import java.util.*;
import java.io.*;

public class Day10 {
    public static void main(String[] args){
        System.out.println(robotShelters("inputs/input.txt",1));
        System.out.println(robotShelters("inputs/input.txt",2));
    }    

    public static long robotShelters(String f, int part){
        ArrayList<char[][]> regions = new ArrayList<>();

        try{
            Scanner s = new Scanner(new File(f));

            ArrayList<String> cur = new ArrayList<>();
            while(s.hasNext()){
                String line = s.nextLine();

                if(line.length() > 0) cur.add(line);
                else regions.add(decodeRegion(cur));
            }
            regions.add(decodeRegion(cur));
            s.close();

        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        return evaluateSteps(regions,part);
    }

    public static char[][] decodeRegion(ArrayList<String> board){
        char[][] res = new char[board.size()][];

        for(int i = 0; i < board.size(); i++){
            res[i] = board.get(i).toCharArray();
        }

        board.clear();
        return res;
    }

    public static long evaluateSteps(ArrayList<char[][]> regions, int part){
        long res = 1;

        for(char[][] region : regions){
            res *= (part == 1 ? findSteps(region) : broadcastSteps(region));
        }

        return res;
    }

    public static long findSteps(char[][] board){
        int m = board.length, n = board[0].length;

        LinkedList<int[]> steps = new LinkedList<>();
        int i = 0;
        for(int r = 0; r < m; r++){
            for(int c = 0; c < n; c++){
                if(board[r][c] == '@'){
                    steps.offer(new int[]{r,c,0,i});
                    i++;
                }
            }
        }

        int res = 0;
        HashSet<String> taken = new HashSet<>();
        HashSet<Integer> finished = new HashSet<>();
        int[][][] visited = new int[m][n][steps.size()];

        int[] x = new int[]{-1,1,0,0};
        int[] y = new int[]{0,0,-1,1};

        while(!steps.isEmpty()){
            int[] step = steps.poll();
            if(finished.contains(step[3])) continue;

            int r = step[0],c = step[1];
            if(board[r][c] == 'S' && !taken.contains(r+","+c)){
                res += step[2]; taken.add(r+","+c); finished.add(step[3]);
            } else{
                for(int j = 0; j < 4; j++){
                    int newR = r + x[j], newC = c + y[j];

                    if(newR >= 0 && newR < m && newC >= 0 && newC < n){
                        if(board[newR][newC] != '#' && visited[newR][newC][step[3]] == 0){
                            steps.offer(new int[]{newR,newC,step[2]+1,step[3]});
                            visited[newR][newC][step[3]] = 1;
                        } 
                    }
                }
            }
        }

        return res;
    }

    public static long broadcastSteps(char[][] region){
        int m = region.length, n = region[0].length;

        ArrayList<int[]> robots = new ArrayList<>();
        ArrayList<int[]> shelters = new ArrayList<>();
        for(int r = 0; r < m; r++){
            for(int c = 0; c < n; c++){
                if(region[r][c] == '@'){
                    robots.add(new int[]{r,c});
                } else if(region[r][c] == 'S'){
                    shelters.add(new int[]{r,c});
                }
            }
        }
        int num = robots.size();

        PriorityQueue<int[][]> steps = new PriorityQueue<>((a,b)->(queueWeight(a,shelters)-queueWeight(b,shelters)));
        int[][] init = new int[num][3];
        for(int i = 0; i < num; i++){
            init[i] = new int[]{robots.get(i)[0], robots.get(i)[1],0};
        }
        steps.offer(init);

        HashMap<String,Integer> visited = new HashMap<>();
        visited.put(generateHash(init),0);

        while(!steps.isEmpty()){
            int[][] step = steps.poll();

            boolean valid = true;
            for(int i = 0; i < num; i++){
                if(region[step[i][0]][step[i][1]] != 'S'){
                    valid = false; break;
                }
            }
            if(valid) return step[0][2];

            int[] x = new int[]{-1,1,0,0};
            int[] y = new int[]{0,0,-1,1};
            for(int i = 0; i < 4; i++){
                int[][] next = new int[num][];

                for(int j = 0; j < num; j++){
                    int newR = step[j][0] + x[i], newC = step[j][1] + y[i];

                    if(newR >= 0 && newR < m && newC >= 0 && newC < n){
                        if(region[newR][newC] != '#'){
                            next[j] = new int[]{newR,newC,step[0][2]+1};
                        } else next[j] = new int[]{step[j][0],step[j][1],step[0][2]+1};
                    } else next[j] = new int[]{step[j][0],step[j][1],step[0][2]+1};
                }

                String hash = generateHash(next);
                if(!visited.containsKey(hash) || visited.get(hash) > next[0][2]){
                    steps.offer(next);
                    visited.put(hash,next[0][2]);
                } 
            }
        }
        return -1;
    }

    public static String generateHash(int[][] next){
        StringBuilder hash = new StringBuilder();

        for(int[] row : next){
            hash.append(row[0]).append(',').append(row[1]).append(',');
        }

        return hash.toString();
    }

    public static int queueWeight(int[][] pos, ArrayList<int[]> shelters){
        int accumulated = pos[0][2];

        int longestDist = 0;
        for(int i = 0; i < pos.length; i++){
            int dist = 
                Math.abs(pos[i][0] - shelters.get(i)[0]) + 
                Math.abs(pos[i][1] - shelters.get(i)[1]);
            
            longestDist = Math.max(longestDist, dist);
        }

        return accumulated + longestDist;
    }
}
