package service;

import domain.Friendship;
import domain.User;

import java.util.*;

public class NetworkAnalysisService {

    private Map<Long, List<Long>> adjList;

    public NetworkAnalysisService() {
        this.adjList = new HashMap<>();
    }

    /**
     * Construiește graful pe baza listelor primite.
     * Această metodă este apelată manual din ConsoleUI sau DuckController.
     */
    public void buildGraph(Iterable<User> users, Iterable<Friendship> friendships) {
        adjList.clear();

        // 1. Inițializăm lista de adiacență pentru toți utilizatorii
        for (User u : users) {
            adjList.put(u.getId(), new ArrayList<>());
        }

        // 2. Adăugăm muchiile (prieteniile)
        for (Friendship f : friendships) {
            Long u1 = f.getUser1().getId();
            Long u2 = f.getUser2().getId();

            // Verificăm dacă userii există în lista de utilizatori dată
            if (adjList.containsKey(u1) && adjList.containsKey(u2)) {
                adjList.get(u1).add(u2);
                adjList.get(u2).add(u1);
            }
        }
    }

    /**
     * Returnează numărul de comunități (componente conexe).
     */
    public int getCommunityCount() {
        if (adjList.isEmpty()) return 0;
        return getCommunities().size();
    }

    /**
     * Returnează lista de ID-uri a celei mai sociabile comunități.
     */
    public List<Long> getMostSocialCommunity() {
        if (adjList.isEmpty()) return new ArrayList<>();

        List<List<Long>> communities = getCommunities();
        List<Long> mostSocial = new ArrayList<>();
        int maxDiameter = -1;

        for (List<Long> component : communities) {
            if (component.size() <= 1) continue; // Ignorăm userii singuri

            int diameter = getDiameter(component);
            if (diameter > maxDiameter) {
                maxDiameter = diameter;
                mostSocial = component;
            }
        }

        // Dacă nu am găsit nimic relevant, returnăm cea mai mare componentă ca fallback
        if (mostSocial.isEmpty() && !communities.isEmpty()) {
            // Sortăm după mărime descrescător
            communities.sort((l1, l2) -> Integer.compare(l2.size(), l1.size()));
            return communities.get(0);
        }

        return mostSocial;
    }

    /**
     * Metoda privată care găsește toate componentele conexe.
     */
    private List<List<Long>> getCommunities() {
        List<List<Long>> communities = new ArrayList<>();
        Set<Long> visited = new HashSet<>();

        for (Long userId : adjList.keySet()) {
            if (!visited.contains(userId)) {
                List<Long> component = new ArrayList<>();
                dfs(userId, visited, component);
                communities.add(component);
            }
        }
        return communities;
    }

    private void dfs(Long current, Set<Long> visited, List<Long> component) {
        visited.add(current);
        component.add(current);

        if (adjList.containsKey(current)) {
            for (Long neighbor : adjList.get(current)) {
                if (!visited.contains(neighbor)) {
                    dfs(neighbor, visited, component);
                }
            }
        }
    }

    /**
     * Calculează diametrul unei componente (Public, pentru că îl folosești în ConsoleUI).
     */
    public int getDiameter(List<Long> component) {
        if (component.isEmpty()) return 0;
        int maxDist = 0;

        // Facem BFS din fiecare nod al componentei pentru a găsi cel mai lung drum scurt
        for (Long node : component) {
            int dist = bfsMaxDist(node, component);
            if (dist > maxDist) {
                maxDist = dist;
            }
        }
        return maxDist;
    }

    private int bfsMaxDist(Long start, List<Long> component) {
        Map<Long, Integer> distance = new HashMap<>();
        Queue<Long> queue = new LinkedList<>();

        queue.add(start);
        distance.put(start, 0);
        int max = 0;

        while (!queue.isEmpty()) {
            Long u = queue.poll();
            int d = distance.get(u);
            if (d > max) max = d;

            if (adjList.containsKey(u)) {
                for (Long v : adjList.get(u)) {
                    // Vizităm doar vecinii care sunt în această componentă și nu au fost vizitați
                    if (component.contains(v) && !distance.containsKey(v)) {
                        distance.put(v, d + 1);
                        queue.add(v);
                    }
                }
            }
        }
        return max;
    }
}