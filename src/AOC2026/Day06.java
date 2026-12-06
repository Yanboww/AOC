package AOC2026;
import java.util.*;
import java.io.*;

public class Day06 {
    public static void main(String[] args){
        System.out.println(lights("inputs/input.txt",1));
        System.out.println(lights("inputs/input.txt",2));

    }

    public static int lights (String f, int part){
        HashMap<Integer, ArrayList<Integer>> edges = new HashMap<>();

        try{
            Scanner s = new Scanner(new File(f));

            while(s.hasNextLine()){
                String line = s.nextLine();
                int u = Integer.parseInt(line.substring(0,line.indexOf("-")));
                int[] vs = Arrays.stream(line.substring(line.indexOf("-")+1).split(",")).mapToInt(Integer::parseInt).toArray();
                
                if(!edges.containsKey(u)) edges.put(u, new ArrayList<>());

                for(int v : vs){
                    if(!edges.containsKey(v)) edges.put(v,new ArrayList<>());

                    edges.get(u).add(v);
                    edges.get(v).add(u);
                }
            }

            s.close();
        } catch(FileNotFoundException e){
            System.out.println("File not found");
        }

        if(part == 1) return findCenter(edges);
        return findPos(edges);
    }

    public static int findCenter(HashMap<Integer,ArrayList<Integer>> edges){
        int id = -1, path = Integer.MAX_VALUE;

        for(int u : edges.keySet()){
            int curMax = findMaximumPath(edges, u);
            if(path > curMax){
                id = u;
                path = curMax;
            }
        }

        return id;
    }

    public static int findPos(HashMap<Integer,ArrayList<Integer>> edges){
        System.out.println("1-2026:"+findPath(edges, 1, 2026).size());
        System.out.println("2-2026:"+findPath(edges, 2, 2026).size());
        System.out.println("3-2026:"+findPath(edges, 3, 2026).size());

        for(int u : edges.keySet()){
            if(edges.get(u).size() == 2){
                System.out.println("corner-1: " + findPath(edges, u, 1).size());
                System.out.println("corner-2: " + findPath(edges, u, 2).size());
                System.out.println("corner-3: " + findPath(edges, u,3).size());
                System.out.println("corner-2026: " + findPath(edges, u, 2026).size());
                System.out.println();
            }
        }
        return 0;
    }

    public static int findMaximumPath(HashMap<Integer,ArrayList<Integer>> edges, int u){
        HashSet<Integer> visited = new HashSet<>();

        LinkedList<int[]> stack = new LinkedList<>();
        stack.push(new int[]{u,0}); visited.add(u);
        int dist = 0;

        while(!stack.isEmpty()){
            int[] val = stack.getLast();
            stack.removeLast();
            dist = Math.max(dist,val[1]);

            for(int v : edges.get(val[0])){
                if(!visited.contains(v)){
                    stack.push(new int[]{v,val[1]+1});
                    visited.add(v);
                }
            }
        }

        return dist;
    }

    public static ArrayList<Integer> findPath(HashMap<Integer,ArrayList<Integer>> edges, int u, int v){
        HashSet<Integer> visited = new HashSet<>();
        visited.add(u);

        HashMap<Integer,Integer> parents = new HashMap<>();
        PriorityQueue<int[]> dks = new PriorityQueue<>((a,b)->a[0]-b[0]);
        dks.offer(new int[]{0,u});
    

        while(!dks.isEmpty()){
            int[] val = dks.poll();
            if(val[1] == v) break;

            for(int dest : edges.get(val[1])){
                if(!visited.contains(dest)){
                    dks.offer(new int[]{val[0]+1,dest});
                    visited.add(dest);
                    parents.put(dest, val[1]);
                }
            }
        }

        ArrayList<Integer> path = new ArrayList<>();
        path.add(v);

        int cur = v;
        while(cur != u){
            path.add(parents.get(cur));
            cur = parents.get(cur);
        }
        Collections.reverse(path);
        return path;
    }
}
