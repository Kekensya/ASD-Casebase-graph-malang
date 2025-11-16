import java.util.*;

public class graphMalang{

    static class Edge{
        String tujuan;
        int jarak;
        int waktu;

        public Edge(String tujuan, int jarak, int waktu){
            this.tujuan = tujuan;
            this.jarak = jarak;
            this.waktu = waktu;
        }
    }

    // adjacency list untuk graph
    private Map<String, List<Edge>> graph = new HashMap<>();

    // untuk menambah lokasi
    public void tambahLokasi(String node){
        graph.putIfAbsent(node, new ArrayList<>());
    }

    // untuk menambah jalur
    public void tambahJalur (String a, String b, int jarak, int waktu){
        graph.get(a).add(new Edge(b, jarak, waktu));
        graph.get(b).add(new Edge(a, jarak, waktu));
    }

    //Bagian BFS apakah bisa pergi
    public boolean bisaPergiBFS(String start, String goal){
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(start);

        while (!queue.isEmpty()){
            String node = queue.poll();

            if(node.equals(goal)){
                return true;
            }

            if(!visited.contains(node)){
                visited.add(node);

                for ( Edge e : graph.get(node)){
                    queue.add(e.tujuan);
                }
            }
        }

        return false;
    }

    public boolean bisaPergiDFS(String start, String goal){
        Set<String> visited = new HashSet<>();
        return dfs(start, goal, visited);

    }

    //Bagian DFS apakah bisa pergi
    public boolean dfs(String node, String goal, Set<String> visited){
        if(node.equals(goal)){
            return true;
        }

        visited.add(node);

        for(Edge e : graph.get(node)){
            if(!visited.contains(e.tujuan)){
                if(dfs(e.tujuan, goal, visited)){
                    return true;
                }
            }
        }

        return false;
    }

    //hasil BFS bisa pergi
    public Result pergiBFS(String start, String goal){
        Queue<PathState> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        queue.add(new PathState(start, new ArrayList<>(List.of(start)), 0, 0));

        while (!queue.isEmpty()){
            PathState current = queue.poll();

            if (current.node.equals(goal)){
                return new Result(current.path, current.totalJarak, current.totalWaktu);
            }

            if (!visited.contains(current.node)){
                visited.add(current.node);

                for (Edge e : graph.get(current.node)){
                    List<String> newPath = new ArrayList<>(current.path);
                    newPath.add(e.tujuan);

                    queue.add(new PathState(e.tujuan,
                            newPath,
                            current.totalJarak + e.jarak,
                            current.totalWaktu + e.waktu));
                }
            }
        }

        return null;
        
    }

    
    public Result pergiDFS(String start, String goal){
        Set<String> visited = new HashSet<>();
        return dfsPath(start, goal, visited, new ArrayList<>(List.of(start)), 0, 0);
    }

    private Result dfsPath(String node, String goal, Set<String> visited,
                           List<String> path, int jarak, int waktu) {

        if (node.equals(goal)) {
            return new Result(path, jarak, waktu);
        }

        visited.add(node);

        for (Edge e : graph.get(node)) {
            if (!visited.contains(e.tujuan)) {

                List<String> newPath = new ArrayList<>(path);
                newPath.add(e.tujuan);

                Result result = dfsPath(
                    e.tujuan, goal, visited,
                    newPath, jarak + e.jarak, waktu + e.waktu
                );

                if (result != null)
                    return result;
            }
        }
        return null;
    }



    // struktur untuk return path, jarak dan waktu
    static class Result {
        List<String> path;
        int jarak;
        int waktu;

        public Result(List<String> path, int jarak, int waktu) {
            this.path = path;
            this.jarak = jarak;
            this.waktu = waktu;
        }
    }

     // ====== State untuk BFS Priority/Queue ======
    static class PathState {
        String node;
        List<String> path;
        int totalJarak;
        int totalWaktu;

        public PathState(String node, List<String> path, int totalJarak, int totalWaktu) {
            this.node = node;
            this.path = path;
            this.totalJarak = totalJarak;
            this.totalWaktu = totalWaktu;
        }
    }

    public static void main(String[] args) {
        graphMalang g = new graphMalang();

        g.tambahLokasi("Stasiun Kota Baru");
        g.tambahLokasi("Museum Brawijaya");
        g.tambahLokasi("Matos");
        g.tambahLokasi("Universitas Brawijaya");

        g.tambahJalur("Stasiun Kota Baru", "Museum Brawijaya", 4, 10);
        g.tambahJalur("Museum Brawijaya", "Matos", 3, 10);
        g.tambahJalur("Matos", "Universitas Brawijaya", 3, 12);

        Scanner scan = new Scanner(System.in);

        System.out.print("Masukkan titik asal : ");
        String asal = scan.nextLine();

        System.out.print("Masukkan titik tujuan : ");
        String tujuan = scan.nextLine();

        //status bisa dijangkau atau tidak dengan BFS
        boolean bisaBFS = g.bisaPergiBFS(asal, tujuan);
        System.out.println("Dari " + asal + " menuju " + tujuan + " (BFS): "
                + (bisaBFS ? "Dapat dijangkau" : "Tidak dapat dijangkau"));

        //status total jarak, waktu BFS
        Result rb = g.pergiBFS(asal, tujuan);
        if (rb != null) {
            System.out.println("\nMenggunakan BFS:");
            System.out.println("Total jarak: " + rb.jarak + " km");
            System.out.println("Total waktu: " + rb.waktu + " menit");
            System.out.println("Jalur: " + rb.path);
        } else {
            System.out.println("\nMenggunakan BFS: Jalur tidak dapat dijangkau");
        }

       //status total jarak, waktu DFS
        Result rd = g.pergiDFS(asal, tujuan);
        if (rd != null) {
            System.out.println("\nMenggunakan DFS:");
            System.out.println("Total jarak: " + rd.jarak + " km");
            System.out.println("Total waktu: " + rd.waktu + " menit");
            System.out.println("Jalur: " + rd.path);
        } else {
            System.out.println("\nMenggunakan DFS: Jalur tidak dapat dijangkau");
        }

    }

}