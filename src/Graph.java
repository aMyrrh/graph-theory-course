import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Graph {
    private boolean directed;
    private final Map<String, Neighbors> allVertices = new HashMap<>();

    public Graph() {
    }

    public Graph(boolean directed) {
        this.directed = directed;
    }

    public Graph(File file) throws IOException {
        try (Scanner reader = new Scanner(file, StandardCharsets.UTF_8)) {
            if (reader.hasNextLine()) {
                String checkDirection = reader.nextLine();
                if (!checkDirection.equals("directed") && !checkDirection.equals("undirected"))
                    throw new IllegalArgumentException("Первая строка файла должна содержать \n " +
                            "информацию об ориентированности графа: directed/undirected");
                directed = checkDirection.equals("directed");
            } else {
                throw new IllegalArgumentException("Заполните файл!");
            }

            while (reader.hasNextLine()) {
                String stringLine = reader.nextLine();
                String pattern = "[\\d\\p{L}]+-[\\d\\p{L}]+";
                if (stringLine.matches(pattern)
                        || stringLine.matches(pattern + " (|-)\\d+(|(\\.\\d+))")
                        || stringLine.matches(pattern + " (|-)\\d+(|(\\.\\d+)) ([ \\d\\p{L}\\p{Punct}])+")
                        || stringLine.matches("[\\d\\p{L}]+")
                ) {
                    String[] line = stringLine.split("[- ]");
                    if (!allVertices.containsKey(line[0]))
                        addVertex(line[0]);
                    if (line.length > 1 && !allVertices.containsKey(line[1]))
                        addVertex(line[1]);
                    if (line.length != 1) {
                        addEdge(stringLine);
                    }
                } else throw new IllegalArgumentException("Неверный формат строки! Правильный формат: \n" +
                        "Имя_вершины1-Имя_вершины2 [вес ребра] [метка ребра]");
            }

        } catch (IOException e) {
            throw new IOException(e);
        }

    }

    public Graph(Graph other) {
        this.directed = other.directed;

        for (String s : other.allVertices.keySet()) {
            this.addVertex(s);
        }

        for (String s : other.allVertices.keySet()) {
            for (Map.Entry<String, EdgeInfo> vertex
                    : other.allVertices.get(s).neighborsMap.entrySet()) {
                if (directed) {
                    this.allVertices.get(s).neighborsMap.put(
                            vertex.getKey(),
                            new EdgeInfo(vertex.getValue())
                    );
                } else {
                    if (!this.allVertices.get(s).neighborsMap.containsKey(vertex.getKey())) {
                        EdgeInfo e = new EdgeInfo(vertex.getValue());
                        this.allVertices.get(s).neighborsMap.put(
                                vertex.getKey(),
                                e
                        );
                        this.allVertices.get(vertex.getKey()).neighborsMap.put(
                                s,
                                e
                        );
                    }
                }
            }
        }
    }


    public void addVertex(String name) {
        if (name.matches("[\\d\\p{L}]+")) {
            if (allVertices.containsKey(name)) {
                throw new IllegalArgumentException("Вершина уже существует!");
            } else
                allVertices.put(name, new Neighbors());
        } else {
            throw new IllegalArgumentException("Введено неверное имя вершины!\n" +
                    "Имя может состоять только из букв и цифр!");
        }
    }


    public void addEdge(String info) {
        String pattern = "[\\d\\p{L}]+-[\\d\\p{L}]+";
        if (info.matches(pattern) || info.matches(pattern + " (|-)\\d+(|(\\.\\d+))")
                || info.matches(pattern + " (|-)\\d+(|(\\.\\d+)) ([ \\d\\p{L}\\p{Punct}])+")) {
            info = info.replaceFirst("-", " ");
            String[] line = info.split(" ", 4);
            if (!allVertices.containsKey(line[0]) || !allVertices.containsKey(line[1]))
                throw new IllegalArgumentException("При вводе вершин допущена ошибка: Подобной пары вершин не существует!");
            Map<String, EdgeInfo> map = allVertices.get(line[0]).neighborsMap;
            Map<String, EdgeInfo> directedMap = allVertices.get(line[1]).neighborsMap;
            if (map.containsKey(line[1])) {
                throw new IllegalArgumentException("При вводе вершин допущена ошибка: Такое ребро уже существует!");
            } else {
                EdgeInfo edgeInfo = new EdgeInfo();
                try {
                    edgeInfo.weight = (line.length > 2) ? Double.parseDouble(line[2]) : null;
                } catch (NumberFormatException e) {
                    throw new NumberFormatException("Неверный формат ввода веса!");
                }
                edgeInfo.label = (line.length > 3) ? line[3] : null;
                map.put(line[1], edgeInfo);
                if (!directed) {
                    directedMap.put(line[0], edgeInfo);
                }
            }
        } else {
            throw new IllegalArgumentException("Введен неверный формат добавления. \n" +
                    "Правильный формат: Вершина1-Вершина2 [вес] [метка]");
        }
    }


    public void addEdge(Edge e) {
        addEdge(e.toString());
    }


    public void deleteVertex(String name) {
        if (allVertices.containsKey(name)) {
            for (Neighbors value : allVertices.values()) {
                value.neighborsMap.remove(name);
            }
            allVertices.remove(name);
        } else
            throw new IllegalArgumentException("Введите существующую вершину!");
    }

    public void deleteEdge(String info) {
        if (info.matches("[\\d\\p{L}]+-[\\d\\p{L}]+")) {
            String[] edge = info.split("-");
            String from = edge[0], to = edge[1];
            if (allVertices.containsKey(from)
                    && allVertices.get(from).neighborsMap.containsKey(to)) {
                allVertices.get(from).neighborsMap.remove(to);
                if (!directed) {
                    allVertices.get(to).neighborsMap.remove(from);
                }
            } else {
                throw new IllegalArgumentException("Введенного ребра не существует!");
            }

        } else {
            throw new IllegalArgumentException("Введен неверный формат удаления. \n" +
                    "Правильный формат: from-to");
        }
    }

    public void deleteEdge(String from, String to) {
        if (allVertices.containsKey(from)
                && allVertices.get(from).neighborsMap.containsKey(to)) {
            allVertices.get(from).neighborsMap.remove(to);
            if (!directed) {
                allVertices.get(to).neighborsMap.remove(from);
            }
        } else {
            throw new IllegalArgumentException("Введенного ребра не существует!");
        }
    }

    public void saveInFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            writer.write(directed ? "directed\n" : "undirected\n");
            Map<String, List<String>> writed = new HashMap<>();
            for (Map.Entry<String, Neighbors> from : allVertices.entrySet()) {
                if (!allVertices.get(from.getKey()).neighborsMap.isEmpty()) {
                    for (Map.Entry<String, EdgeInfo> to : from.getValue().neighborsMap.entrySet()) {
                        if (!directed) {
                            if (writed.containsKey(from.getKey()) && writed.get(from.getKey()).contains(to.getKey()) ||
                                    writed.containsKey(to.getKey()) && writed.get(to.getKey()).contains(from.getKey()))
                                continue;
                        }
                        writer.write(from.getKey() + "-" + to.getKey());
                        if (to.getValue().weight != null) {
                            writer.write(" " + to.getValue().weight);
                        }
                        if (to.getValue().label != null) {
                            writer.write(" " + to.getValue().label);
                        }
                        writer.write("\n");
                        writed.putIfAbsent(from.getKey(), new ArrayList<>());
                        writed.get(from.getKey()).add(to.getKey());
                    }
                } else {
                    writer.write(from.getKey() + "\n");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append(directed ? "directed\n" : "undirected\n");
        for (Map.Entry<String, Neighbors> from : allVertices.entrySet()) {
            if (!allVertices.get(from.getKey()).neighborsMap.isEmpty()) {
                result.append(from.getKey()).append(": ");
                for (Map.Entry<String, EdgeInfo> to : from.getValue().neighborsMap.entrySet()) {
                    result.append(to.getKey());
                    if (to.getValue().weight != null || to.getValue().label != null) {
                        result.append("(");
                        if (to.getValue().weight != null) {
                            result.append(to.getValue().weight);
                            if (to.getValue().label != null) {
                                result.append('-');
                            }
                        }
                        if (to.getValue().label != null) {
                            result.append(to.getValue().label);
                        }
                        result.append(")");
                    }
                    result.append(", ");
                }
                result.delete(result.lastIndexOf(","), result.lastIndexOf(",") + 2);
                result.append('\n');
            } else {
                result.append(from.getKey()).append("\n");
            }
        }
        return result.toString();
    }

    public List<Edge> getListOfEdges() {
        List<Edge> result = new ArrayList<>();
        for (Map.Entry<String, Neighbors> from : allVertices.entrySet()) {
            if (!allVertices.get(from.getKey()).neighborsMap.isEmpty()) {
                for (Map.Entry<String, EdgeInfo> to : from.getValue().neighborsMap.entrySet()) {
                    Edge e = new Edge(from.getKey(), to.getKey(), to.getValue().weight, to.getValue().label);
                    if (!directed) {
                        Edge e1 = new Edge(to.getKey(), from.getKey(), to.getValue().weight, to.getValue().label);
                        if (result.contains(e1) || result.contains(e))
                            continue;
                    }
                    result.add(e);
                }
            }
        }
        return result;
    }

    public List<String> getAllInputVertices(String name) {
        if (directed) {
            if (allVertices.containsKey(name)) {
                List<Edge> edgeList = getListOfEdges();
                List<String> result = new ArrayList<>();
                for (Edge edge : edgeList) {
                    if (edge.to().equals(name)) {
                        result.add(edge.from());
                    }
                }
                return result;
            } else {
                throw new IllegalArgumentException("Введите существующую вершину!");
            }
        } else
            throw new IllegalArgumentException("Граф неориентированный!");
    }

    // Под висячей вершиной понимаем вершину степени 1 для неорграфа и вершины, для которой исходят, заходят
    // или исходят и заходят пути только из одной вершины. Петли не влияют на результат
    public List<String> getLeafVertices() {
        Map<String, List<String>> allDistinctEdges = new HashMap<>();
        List<String> result = new ArrayList<>();
        List<Edge> edgeList = getListOfEdges();
        for (Edge edge : edgeList) {
            allDistinctEdges.putIfAbsent(edge.from(), new ArrayList<>());
            allDistinctEdges.putIfAbsent(edge.to(), new ArrayList<>());
            if (!edge.from().equals(edge.to()) &&
                    !allDistinctEdges.get(edge.from()).contains(edge.to()) &&
                    !allDistinctEdges.get(edge.to()).contains(edge.from())) {
                allDistinctEdges.get(edge.from()).add(edge.to());
                allDistinctEdges.get(edge.to()).add(edge.from());
            }
        }
        for (Map.Entry<String, List<String>> stringListEntry : allDistinctEdges.entrySet()) {
            if (stringListEntry.getValue().size() == 1)
                result.add(stringListEntry.getKey());
        }
        return result;
    }

    // Решил сохранять петлю у висячей вершины, так как она не влияет на свойство листа в нашем контексте
    public Graph graphWithoutLeafVertices() {
        List<Edge> edges = getListOfEdges();
        List<String> listOfLeafVertices = getLeafVertices();
        Graph newGraph = new Graph(this);
        for (String leafVertex : listOfLeafVertices) {
            newGraph.deleteVertex(leafVertex);
            newGraph.addVertex(leafVertex);
            for (Edge e : edges) {
                if (e.from().equals(leafVertex) && e.from().equals(e.to()))
                    newGraph.addEdge(e);
            }
        }
        return newGraph;
    }

    public List<String> findPathAvoiding(String from, String to, String forbidden) {
        checkVertexExists(from);
        checkVertexExists(to);
        checkVertexExists(forbidden);
        List<String> path = new ArrayList<>();
        if (from.equals(forbidden) || to.equals(forbidden))
            return path;
        Set<String> visited = new HashSet<>();
        visited.add(forbidden);
        dfs(from, to, visited, path);
        return path;
    }

    private boolean dfs(String current, String target, Set<String> visited, List<String> path) {
        visited.add(current);
        path.add(current);
        if (current.equals(target))
            return true;
        for (String next : allVertices.get(current).neighborsMap.keySet()) {
            if (!visited.contains(next) && dfs(next, target, visited, path))
                return true;
        }
        path.remove(path.size() - 1); // тупик: откатываемся на шаг назад
        return false;
    }


    public int shortestDistance(String from, String to) {
        checkVertexExists(from);
        checkVertexExists(to);
        Map<String, Integer> distance = new HashMap<>();
        Queue<String> queue = new ArrayDeque<>();
        distance.put(from, 0);
        queue.add(from);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(to))
                return distance.get(current);
            for (String next : allVertices.get(current).neighborsMap.keySet()) {
                if (!distance.containsKey(next)) {
                    distance.put(next, distance.get(current) + 1);
                    queue.add(next);
                }
            }
        }
        return -1;
    }

    private void checkVertexExists(String name) {
        if (!allVertices.containsKey(name))
            throw new IllegalArgumentException("Вершины \"" + name + "\" не существует!");
    }


    public Graph minimumSpanningTree() {
        if (directed)
            throw new IllegalArgumentException("Каркас строится только для неориентированного графа!");
        if (allVertices.isEmpty())
            throw new IllegalArgumentException("Граф пуст!");
        for (Edge edge : getListOfEdges()) {
            if (edge.weight() == null)
                throw new IllegalArgumentException("У всех рёбер должен быть вес! Нет веса у ребра " +
                        edge.from() + "-" + edge.to());
        }

        Graph tree = new Graph(false);
        for (String vertex : allVertices.keySet())
            tree.addVertex(vertex);

        PriorityQueue<Edge> queue = new PriorityQueue<>(Comparator.comparingDouble(Edge::weight));
        Set<String> inTree = new HashSet<>();

        String start = allVertices.keySet().iterator().next();
        inTree.add(start);
        addEdgesToQueue(start, inTree, queue);

        while (!queue.isEmpty() && inTree.size() < allVertices.size()) {
            Edge edge = queue.poll();
            if (inTree.contains(edge.to()))
                continue;
            EdgeInfo info = new EdgeInfo(edge.weight(), edge.label());
            tree.allVertices.get(edge.from()).neighborsMap.put(edge.to(), info);
            tree.allVertices.get(edge.to()).neighborsMap.put(edge.from(), info);
            inTree.add(edge.to());
            addEdgesToQueue(edge.to(), inTree, queue);
        }

        if (inTree.size() < allVertices.size())
            throw new IllegalArgumentException("Граф несвязный: каркас построить нельзя!");
        return tree;
    }


    private void addEdgesToQueue(String from, Set<String> inTree, PriorityQueue<Edge> queue) {
        for (Map.Entry<String, EdgeInfo> neighbor : allVertices.get(from).neighborsMap.entrySet()) {
            if (!inTree.contains(neighbor.getKey())) {
                queue.add(new Edge(from, neighbor.getKey(), neighbor.getValue().weight, neighbor.getValue().label));
            }
        }
    }


    public Map<String, Double> dijkstra(String source) {
        checkVertexExists(source);
        checkWeightsForShortestPaths();

        Map<String, Double> distance = new HashMap<>();
        for (String vertex : allVertices.keySet())
            distance.put(vertex, Double.POSITIVE_INFINITY);
        distance.put(source, 0.0);

        PriorityQueue<VertexDistance> queue = new PriorityQueue<>(Comparator.comparingDouble(VertexDistance::distance));
        queue.add(new VertexDistance(source, 0.0));
        Set<String> done = new HashSet<>();

        while (!queue.isEmpty()) {
            VertexDistance current = queue.poll();
            if (!done.add(current.vertex()))
                continue;
            for (Map.Entry<String, EdgeInfo> neighbor : allVertices.get(current.vertex()).neighborsMap.entrySet()) {
                double candidate = current.distance() + neighbor.getValue().weight;
                if (candidate < distance.get(neighbor.getKey())) {
                    distance.put(neighbor.getKey(), candidate);
                    queue.add(new VertexDistance(neighbor.getKey(), candidate));
                }
            }
        }
        return distance;
    }


    private void checkWeightsForShortestPaths() {
        for (Edge edge : getListOfEdges()) {
            if (edge.weight() == null)
                throw new IllegalArgumentException("У всех рёбер должен быть вес! Нет веса у ребра " +
                        edge.from() + "-" + edge.to());
            if (edge.weight() < 0)
                throw new IllegalArgumentException("В графе не должно быть рёбер отрицательного веса! Ребро " +
                        edge.from() + "-" + edge.to() + " имеет вес " + edge.weight());
        }
    }


    public PathInfo bellmanFord(String from, String to) {
        checkVertexExists(from);
        checkVertexExists(to);

        Map<String, Double> distance = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        for (String vertex : allVertices.keySet())
            distance.put(vertex, Double.POSITIVE_INFINITY);
        distance.put(from, 0.0);

        for (int pass = 1; pass < allVertices.size(); pass++) {
            boolean changed = false;
            for (Map.Entry<String, Neighbors> start : allVertices.entrySet()) {
                double distanceToStart = distance.get(start.getKey());
                if (Double.isInfinite(distanceToStart))
                    continue;
                for (Map.Entry<String, EdgeInfo> arc : start.getValue().neighborsMap.entrySet()) {
                    double candidate = distanceToStart + arc.getValue().weight;
                    if (candidate < distance.get(arc.getKey())) {
                        distance.put(arc.getKey(), candidate);
                        parent.put(arc.getKey(), start.getKey());
                        changed = true;
                    }
                }
            }
            if (!changed)
                break;
        }

        // Проверка наличия цикла отрицательного веса, достижимого из from
        for (Map.Entry<String, Neighbors> start : allVertices.entrySet()) {
            double distanceToStart = distance.get(start.getKey());
            if (Double.isInfinite(distanceToStart))
                continue;
            for (Map.Entry<String, EdgeInfo> arc : start.getValue().neighborsMap.entrySet()) {
                double candidate = distanceToStart + arc.getValue().weight;
                if (candidate < distance.get(arc.getKey())) {
                    throw new IllegalArgumentException("В графе обнаружен цикл отрицательного веса!");
                }
            }
        }

        if (Double.isInfinite(distance.get(to)))
            return new PathInfo(new ArrayList<>(), Double.POSITIVE_INFINITY);

        List<String> path = new ArrayList<>();
        for (String vertex = to; vertex != null; vertex = parent.get(vertex))
            path.add(vertex);
        Collections.reverse(path);
        return new PathInfo(path, distance.get(to));
    }


    public List<String> verticesWithinDistanceTo(String target, double maxDistance) {
        if (!directed)
            throw new IllegalArgumentException("Операция доступна только для ориентированного графа!");
        checkVertexExists(target);
        checkWeightsExist();

        Map<String, Double> distanceToTarget = new HashMap<>();
        for (String vertex : allVertices.keySet()) {
            distanceToTarget.put(vertex, Double.POSITIVE_INFINITY);
        }
        distanceToTarget.put(target, 0.0);

        int n = allVertices.size();
        for (int pass = 1; pass < n; pass++) {
            boolean changed = false;
            for (Map.Entry<String, Neighbors> fromEntry : allVertices.entrySet()) {
                String from = fromEntry.getKey();
                for (Map.Entry<String, EdgeInfo> toEntry : fromEntry.getValue().neighborsMap.entrySet()) {
                    String to = toEntry.getKey();
                    double weight = toEntry.getValue().weight;
                    if (!Double.isInfinite(distanceToTarget.get(to))) {
                        double candidate = distanceToTarget.get(to) + weight;
                        if (candidate < distanceToTarget.get(from)) {
                            distanceToTarget.put(from, candidate);
                            changed = true;
                        }
                    }
                }
            }
            if (!changed) {
                break;
            }
        }

        Set<String> affectedByNegativeCycle = new HashSet<>();
        for (Map.Entry<String, Neighbors> fromEntry : allVertices.entrySet()) {
            String from = fromEntry.getKey();
            for (Map.Entry<String, EdgeInfo> toEntry : fromEntry.getValue().neighborsMap.entrySet()) {
                String to = toEntry.getKey();
                double weight = toEntry.getValue().weight;
                if (!Double.isInfinite(distanceToTarget.get(to))
                        && distanceToTarget.get(to) + weight < distanceToTarget.get(from)) {
                    affectedByNegativeCycle.add(from);
                }
            }
        }

        // Строим список предшественников (v -> u для исходной дуги u -> v),
        // чтобы быстро обойти все вершины, имеющие путь в цикл отрицательного веса
        Map<String, List<String>> incomingVertices = new HashMap<>();
        for (String vertex : allVertices.keySet()) {
            incomingVertices.put(vertex, new ArrayList<>());
        }
        for (Map.Entry<String, Neighbors> entry : allVertices.entrySet()) {
            String from = entry.getKey();
            for (String to : entry.getValue().neighborsMap.keySet()) {
                incomingVertices.get(to).add(from);
            }
        }

        Queue<String> queue = new ArrayDeque<>(affectedByNegativeCycle);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String pred : incomingVertices.get(current)) {
                if (affectedByNegativeCycle.add(pred)) {
                    queue.add(pred);
                }
            }
        }

        List<String> result = new ArrayList<>();
        for (String vertex : allVertices.keySet()) {
            if (affectedByNegativeCycle.contains(vertex)) {
                result.add(vertex);
            } else {
                double dist = distanceToTarget.get(vertex);
                if (!Double.isInfinite(dist) && dist <= maxDistance) {
                    result.add(vertex);
                }
            }
        }
        return result;
    }

    private void checkWeightsExist() {
        for (Edge edge : getListOfEdges()) {
            if (edge.weight() == null)
                throw new IllegalArgumentException("У всех рёбер должен быть вес! Нет веса у ребра " +
                        edge.from() + "-" + edge.to());
        }
    }

    public MaxFlowResult maxFlow(String source, String sink) {
        if (!directed)
            throw new IllegalArgumentException("Максимальный поток ищется только для ориентированного графа!");
        checkVertexExists(source);
        checkVertexExists(sink);
        if (source.equals(sink))
            throw new IllegalArgumentException("Исток и сток должны быть разными вершинами!");

        for (Edge edge : getListOfEdges()) {
            if (edge.weight() == null)
                throw new IllegalArgumentException("У всех рёбер должна быть задана пропускная способность (вес)! Нет веса у ребра " +
                        edge.from() + "-" + edge.to());
            if (edge.weight() < 0)
                throw new IllegalArgumentException("Пропускная способность не может быть отрицательной! Ребро " +
                        edge.from() + "-" + edge.to() + " имеет вес " + edge.weight());
        }

        List<String> vertices = new ArrayList<>(allVertices.keySet());
        Map<String, Integer> vertexIndex = new HashMap<>();
        for (int i = 0; i < vertices.size(); i++) {
            vertexIndex.put(vertices.get(i), i);
        }

        int n = vertices.size();
        int s = vertexIndex.get(source);
        int t = vertexIndex.get(sink);

        List<List<ResidualEdge>> adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }

        List<ResidualEdge> originalEdges = new ArrayList<>();
        for (Map.Entry<String, Neighbors> fromEntry : allVertices.entrySet()) {
            int u = vertexIndex.get(fromEntry.getKey());
            for (Map.Entry<String, EdgeInfo> toEntry : fromEntry.getValue().neighborsMap.entrySet()) {
                int v = vertexIndex.get(toEntry.getKey());
                double cap = toEntry.getValue().weight;
                String label = toEntry.getValue().label;

                ResidualEdge forward = new ResidualEdge(fromEntry.getKey(), toEntry.getKey(), v, cap, label, 0);
                ResidualEdge backward = new ResidualEdge(toEntry.getKey(), fromEntry.getKey(), u, 0.0, null, 0);
                forward.rev = adj.get(v).size();
                backward.rev = adj.get(u).size();

                adj.get(u).add(forward);
                adj.get(v).add(backward);
                originalEdges.add(forward);
            }
        }

        double totalFlow = 0.0;
        int[] level = new int[n];

        while (dinicBfs(s, t, adj, level)) {
            int[] ptr = new int[n];
            while (true) {
                double pushed = dinicDfs(s, t, Double.POSITIVE_INFINITY, adj, level, ptr);
                if (pushed <= 1e-12)
                    break;
                totalFlow += pushed;
            }
        }

        List<Edge> flowEdges = new ArrayList<>();
        for (ResidualEdge edge : originalEdges) {
            double flowValue = Math.max(0.0, Math.min(edge.capacity, edge.flow));
            flowEdges.add(new Edge(edge.from, edge.to, flowValue, edge.label));
        }

        return new MaxFlowResult(totalFlow, flowEdges);
    }

    private boolean dinicBfs(int s, int t, List<List<ResidualEdge>> adj, int[] level) {
        Arrays.fill(level, -1);
        level[s] = 0;
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(s);

        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (ResidualEdge edge : adj.get(u)) {
                if (level[edge.toIndex] < 0 && edge.capacity - edge.flow > 1e-12) {
                    level[edge.toIndex] = level[u] + 1;
                    queue.add(edge.toIndex);
                }
            }
        }
        return level[t] >= 0;
    }

    private double dinicDfs(int u, int t, double pushed, List<List<ResidualEdge>> adj, int[] level, int[] ptr) {
        if (pushed <= 1e-12 || u == t)
            return pushed;

        for (; ptr[u] < adj.get(u).size(); ptr[u]++) {
            ResidualEdge edge = adj.get(u).get(ptr[u]);
            double available = edge.capacity - edge.flow;
            if (level[edge.toIndex] != level[u] + 1 || available <= 1e-12)
                continue;

            double tr = dinicDfs(edge.toIndex, t, Math.min(pushed, available), adj, level, ptr);
            if (tr <= 1e-12)
                continue;

            edge.flow += tr;
            adj.get(edge.toIndex).get(edge.rev).flow -= tr;
            return tr;
        }
        return 0.0;
    }
}


// Содержит инфу о ребрах / дугах соседних к одной вершине: направление, вес, метка
class Neighbors {
    Map<String, EdgeInfo> neighborsMap = new HashMap<>();

    public Neighbors() {
    }
}

// Содержит инфу о дуге / ребре
class EdgeInfo {
    Double weight;
    String label;

    public EdgeInfo() {
    }

    public EdgeInfo(Double weight, String label) {
        this.label = label;
        this.weight = weight;
    }

    public EdgeInfo(EdgeInfo other) {
        this.weight = other.weight;
        this.label = other.label;
    }
}

// Содержит инфу для списка ребер
record Edge(String from,
            String to,
            Double weight,
            String label) {
    @Override
    public String toString() {
        return from + "-" + to + ((weight == null) ? "" : " " + weight) + ((label == null) ? "" : " " + label);
    }
}

// пара с вершиной и расстоянием до нее для алгоритма Дейкстры
record VertexDistance(String vertex, double distance) {
}

// содержит кратчайший путь (вершины по порядку) и его длину
record PathInfo(List<String> path, double length) {
}

// Ребро остаточной сети для алгоритма Диница: хранит исходные данные ребра,
// текущий поток, пропускную способность и индекс обратного ребра
class ResidualEdge {
    final String from;
    final String to;
    final int toIndex;
    final double capacity;
    final String label;
    double flow;
    int rev;

    ResidualEdge(String from, String to, int toIndex, double capacity, String label, double flow) {
        this.from = from;
        this.to = to;
        this.toIndex = toIndex;
        this.capacity = capacity;
        this.label = label;
        this.flow = flow;
    }
}

// Результат расчёта максимального потока: величина потока и список рёбер с итоговыми значениями потока
record MaxFlowResult(double maxFlow, List<Edge> flowEdges) {
}