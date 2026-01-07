package com.simats.gcode.gcode;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.simats.gcode.R;

public class GcodeConverter {

    private static final int MAX_CIRCUMFERENCE_RADIUS = 20;
    private static final List<List<Point>> CIRCUMFERENCES = generateCircumferences(MAX_CIRCUMFERENCE_RADIUS);

    public static String convert(Bitmap image, int threshold, boolean invert) {
        if (image == null) {
            return "";
        }

        Bitmap edgesImage = sobel(image, invert);
        boolean[][] binaryEdges = convertToBinaryEdges(edgesImage, threshold);

        EdgesToGcode converter = new EdgesToGcode(binaryEdges);
        Graph graph = converter.buildGraph();

        return graph.toGcode();
    }

    private static Bitmap sobel(Bitmap image, boolean invert) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = new int[width * height];
        image.getPixels(pixels, 0, width, 0, 0, width, height);

        int[][] gray = new int[width][height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = pixels[y * width + x];
                int r = Color.red(pixel);
                int g = Color.green(pixel);
                int b = Color.blue(pixel);
                gray[x][y] = (r + g + b) / 3;
                if (invert) {
                    gray[x][y] = 255 - gray[x][y];
                }
            }
        }

        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        float max = 0;
        float[][] magnitude = new float[width][height];

        int[][] kernelX = {{-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}};
        int[][] kernelY = {{-1, -2, -1}, {0, 0, 0}, {1, 2, 1}};

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                float sumX = 0;
                float sumY = 0;
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        sumX += gray[x + kx][y + ky] * kernelX[ky + 1][kx + 1];
                        sumY += gray[x + kx][y + ky] * kernelY[ky + 1][kx + 1];
                    }
                }
                float mag = (float) Math.hypot(sumX, sumY);
                magnitude[x][y] = mag;
                if (mag > max) {
                    max = mag;
                }
            }
        }

        if (max == 0) max = 1; // Avoid division by zero

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int value = (int) (255 * magnitude[x][y] / max);
                result.setPixel(x, y, Color.rgb(value, value, value));
            }
        }

        return result;
    }

    private static boolean[][] convertToBinaryEdges(Bitmap edges, int threshold) {
        int width = edges.getWidth();
        int height = edges.getHeight();
        boolean[][] result = new boolean[width][height];
        int[] pixels = new int[width * height];
        edges.getPixels(pixels, 0, width, 0, 0, width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = pixels[y * width + x];
                result[x][y] = Color.red(pixel) >= threshold;
                 if (Color.alpha(pixel) < threshold) {
                    result[x][y] = false;
                }
            }
        }
        return result;
    }
    
    private static List<List<Point>> generateCircumferences(int maxRadius) {
        List<List<Point>> circumferences = new ArrayList<>();
        for (int r = 0; r <= maxRadius; r++) {
            Set<Point> points = new HashSet<>();
            if (r == 0) {
                points.add(new Point(0, 0));
            } else {
                int x = r, y = 0;
                points.add(new Point(x, y));
                points.add(new Point(-x, y));
                points.add(new Point(x, -y));
                points.add(new Point(-x, -y));
                points.add(new Point(y, x));
                points.add(new Point(-y, x));
                points.add(new Point(y, -x));
                points.add(new Point(-y, -x));

                int p = 1 - r;
                while (x > y) {
                    y++;
                    if (p <= 0) {
                        p = p + 2 * y + 1;
                    } else {
                        x--;
                        p = p + 2 * y - 2 * x + 1;
                    }
                    if (x < y) break;

                    points.add(new Point(x, y));
                    points.add(new Point(-x, y));
                    points.add(new Point(x, -y));
                    points.add(new Point(-x, -y));

                    if (x != y) {
                        points.add(new Point(y, x));
                        points.add(new Point(-y, x));
                        points.add(new Point(y, -x));
                        points.add(new Point(-y, -x));
                    }
                }
            }
            List<Point> sortedPoints = new ArrayList<>(points);
            Collections.sort(sortedPoints, (p1, p2) -> {
                double angle1 = Math.atan2(p1.y, p1.x);
                double angle2 = Math.atan2(p2.y, p2.x);
                return Double.compare(angle1, angle2);
            });
            circumferences.add(sortedPoints);
        }
        return circumferences;
    }
    
    private static class CircularRange {
        int begin, end;
        boolean value;

        CircularRange(int begin, int end, boolean value) {
            this.begin = begin;
            this.end = end;
            this.value = value;
        }

        int halfway() {
            return (begin + end) / 2;
        }
    }

    private static class Graph {
        static class Node {
            final int x, y, index;
            final Map<Integer, Boolean> connections = new HashMap<>();

            Node(Point point, int index) {
                this.x = point.x;
                this.y = point.y;
                this.index = index;
            }

            void addConnection(int to) {
                connections.put(to, false);
            }
        }

        final List<Node> nodes = new ArrayList<>();

        int addNode(Point point) {
            int index = nodes.size();
            nodes.add(new Node(point, index));
            return index;
        }

        void addConnection(int a, int b) {
            nodes.get(a).addConnection(b);
            nodes.get(b).addConnection(a);
        }
        
        double distance(int a, int b) {
            Node nodeA = nodes.get(a);
            Node nodeB = nodes.get(b);
            return Math.hypot(nodeA.x - nodeB.x, nodeA.y - nodeB.y);
        }

        String toGcode() {
            StringBuilder gcode = new StringBuilder();
            if (nodes.isEmpty()) return "";

            Set<Integer> possibleStartingNodes = new HashSet<>();
            for (int i = 0; i < nodes.size(); i++) {
                if (nodes.get(i).connections.size() % 2 != 0) {
                    possibleStartingNodes.add(i);
                }
            }

            if (!possibleStartingNodes.isEmpty()) {
                int currentNode = possibleStartingNodes.iterator().next();
                while (true) {
                    possibleStartingNodes.remove(currentNode);
                    int pathEndNode = pathGcode(currentNode, false, gcode);

                    if (nodes.get(currentNode).connections.isEmpty()) {
                        gcode.append(String.format(Locale.US, "G1 X%d Y%d\n", nodes.get(currentNode).y, -nodes.get(currentNode).x));
                    } else {
                        possibleStartingNodes.remove(pathEndNode);
                    }

                    if (possibleStartingNodes.isEmpty()) break;

                    int finalPathEndNode = pathEndNode;
                    currentNode = Collections.min(possibleStartingNodes, Comparator.comparingDouble(node -> distance(finalPathEndNode, node)));
                }
            }

            Set<Integer> cycleNodes = new HashSet<>();
             for (int i = 0; i < nodes.size(); i++) {
                for(boolean used : nodes.get(i).connections.values()) {
                    if (!used) {
                        cycleNodes.add(i);
                        break;
                    }
                }
            }

            if (!cycleNodes.isEmpty()) {
                int currentNode = cycleNodes.iterator().next();
                while(true) {
                    cyclePathGcode(currentNode, false, gcode, cycleNodes);
                    if (cycleNodes.isEmpty()) break;
                    
                    int finalCurrentNode = currentNode;
                    currentNode = Collections.min(cycleNodes, Comparator.comparingDouble(node -> distance(finalCurrentNode, node)));
                }
            }

            return gcode.toString();
        }

        private int pathGcode(int i, boolean insidePath, StringBuilder gcode) {
            gcode.append(String.format(Locale.US, "G%d X%d Y%d\n", insidePath ? 1 : 0, nodes.get(i).y, -nodes.get(i).x));
            
            for (Map.Entry<Integer, Boolean> entry : nodes.get(i).connections.entrySet()) {
                if (!entry.getValue()) {
                    entry.setValue(true);
                    nodes.get(entry.getKey()).connections.put(i, true);
                    return pathGcode(entry.getKey(), true, gcode);
                }
            }
            return i;
        }
        
        private void cyclePathGcode(int i, boolean insidePath, StringBuilder gcode, Set<Integer> cycleNodes) {
            gcode.append(String.format(Locale.US, "G%d X%d Y%d\n", insidePath ? 1 : 0, nodes.get(i).y, -nodes.get(i).x));
            
            List<Integer> unusedConnections = new ArrayList<>();
            for(Map.Entry<Integer, Boolean> entry : nodes.get(i).connections.entrySet()) {
                if (!entry.getValue()) {
                    unusedConnections.add(entry.getKey());
                }
            }

            if (!unusedConnections.isEmpty()) {
                int connTo = unusedConnections.get(0);
                nodes.get(i).connections.put(connTo, true);
                nodes.get(connTo).connections.put(i, true);
                cyclePathGcode(connTo, true, gcode, cycleNodes);
            }

            boolean stillHasUnused = false;
            for(boolean used : nodes.get(i).connections.values()) {
                if(!used) {
                    stillHasUnused = true;
                    break;
                }
            }
            if(!stillHasUnused) {
                cycleNodes.remove(i);
            }
        }
    }

    private static class EdgesToGcode {
        private final boolean[][] edges;
        private final int[][] ownerNode;
        private final int xSize, ySize;
        private final Graph graph = new Graph();

        EdgesToGcode(boolean[][] edges) {
            this.edges = edges;
            this.xSize = edges.length;
            this.ySize = edges[0].length;
            this.ownerNode = new int[xSize][ySize];
            for (int[] row : ownerNode) {
                Arrays.fill(row, -1);
            }
        }

        Graph buildGraph() {
            for (int x = 0; x < xSize; x++) {
                for (int y = 0; y < ySize; y++) {
                    if (edges[x][y] && ownerNode[x][y] == -1) {
                        RadiusAndPoints next = getNextPoints(new Point(x,y));
                        if(next.radius == 0) {
                            addNodeAndPropagate(new Point(x, y));
                        } else {
                            for (Point nextPoint : next.points) {
                                if(ownerNode[nextPoint.x][nextPoint.y] == -1) {
                                     addNodeAndPropagate(nextPoint);
                                }
                            }
                        }
                    }
                }
            }
            return graph;
        }
        
        private void addNodeAndPropagate(Point point) {
            int nodeIndex = graph.addNode(point);
            propagate(point, nodeIndex);
        }

        private void propagate(Point point, int currentNodeIndex) {
            RadiusAndPoints next = getNextPoints(point);
            
            Set<Integer> allConnectedNodes = new HashSet<>();
            
            ownerNode[point.x][point.y] = -1; // Allow DFS to start
            setSeenDFS(point.x, point.y, point, next.radius, currentNodeIndex, allConnectedNodes);

            for (int nodeIndex : allConnectedNodes) {
                 graph.addConnection(currentNodeIndex, nodeIndex);
            }

            List<Point> validNextPoints = new ArrayList<>();
            for (Point nextPoint : next.points) {
                if (ownerNode[nextPoint.x][nextPoint.y] == currentNodeIndex) {
                    validNextPoints.add(nextPoint);
                }
            }

            for (Point nextPoint : validNextPoints) {
                int nodeIndex = graph.addNode(nextPoint);
                graph.addConnection(currentNodeIndex, nodeIndex);
                propagate(nextPoint, nodeIndex);
            }
            ownerNode[point.x][point.y] = currentNodeIndex;
        }

        private void setSeenDFS(int x, int y, Point center, int radius, int currentNodeIndex, Set<Integer> allConnectedNodes) {
            if (x < 0 || x >= xSize || y < 0 || y >= ySize || Math.hypot(x - center.x, y - center.y) > radius + 0.5 || !edges[x][y] || ownerNode[x][y] == currentNodeIndex) {
                return;
            }

            if(ownerNode[x][y] != -1) {
                allConnectedNodes.add(ownerNode[x][y]);
            }
            ownerNode[x][y] = currentNodeIndex;

            setSeenDFS(x + 1, y, center, radius, currentNodeIndex, allConnectedNodes);
            setSeenDFS(x - 1, y, center, radius, currentNodeIndex, allConnectedNodes);
            setSeenDFS(x, y + 1, center, radius, currentNodeIndex, allConnectedNodes);
            setSeenDFS(x, y - 1, center, radius, currentNodeIndex, allConnectedNodes);
        }

        private static class RadiusAndPoints {
            final int radius;
            final List<Point> points;
            RadiusAndPoints(int radius, List<Point> points) { this.radius = radius; this.points = points; }
        }

        private RadiusAndPoints getNextPoints(Point center) {
            int bestRadius = 0;
            List<Boolean> circularArray = getCircularArray(center, 0, null);
            List<List<CircularRange>> allRanges = new ArrayList<>();
            allRanges.add(toCircularRanges(circularArray));

            for (int r = 1; r < CIRCUMFERENCES.size(); r++) {
                circularArray = getCircularArray(center, r, circularArray);
                allRanges.add(toCircularRanges(circularArray));

                if (allRanges.get(r).size() > allRanges.get(bestRadius).size()) {
                    bestRadius = r;
                }
                if (allRanges.get(bestRadius).size() >= 4 && allRanges.get(r-1).size() >= allRanges.get(r).size()) {
                    break;
                }
            }
            
            if (bestRadius == 0) {
                return new RadiusAndPoints(0, Collections.emptyList());
            }

            List<Point> points = new ArrayList<>();
            for (CircularRange range : allRanges.get(bestRadius)) {
                if (range.value) {
                    int circumferenceIndex = range.halfway();
                    if (circumferenceIndex < 0) {
                        circumferenceIndex += CIRCUMFERENCES.get(bestRadius).size();
                    }
                    circumferenceIndex %= CIRCUMFERENCES.get(bestRadius).size();

                    Point p = CIRCUMFERENCES.get(bestRadius).get(circumferenceIndex);
                    int x = center.x + p.x;
                    int y = center.y + p.y;
                    if (x >= 0 && x < xSize && y >= 0 && y < ySize && ownerNode[x][y] == -1) {
                        points.add(new Point(x,y));
                    }
                }
            }
            return new RadiusAndPoints(bestRadius, points);
        }

        private List<Boolean> getCircularArray(Point center, int r, List<Boolean> smallerArray) {
            List<Point> circumference = CIRCUMFERENCES.get(r);
            List<Boolean> circularArray = new ArrayList<>(Collections.nCopies(circumference.size(), false));
            
            if (smallerArray == null) {
                smallerArray = Collections.nCopies(1, true);
            }
            
            float ratio = (float) smallerArray.size() / circumference.size();

            for (int i = 0; i < circumference.size(); i++) {
                Point p = circumference.get(i);
                int x = center.x + p.x;
                int y = center.y + p.y;

                if (x < 0 || x >= xSize || y < 0 || y >= ySize) {
                    circularArray.set(i, false);
                } else {
                     float iSmaller = i * ratio;
                     int a = (int) Math.floor(iSmaller);
                     int b = (int) Math.ceil(iSmaller);
                     if (!smallerArray.get(a % smallerArray.size()) && (b >= smallerArray.size() || !smallerArray.get(b % smallerArray.size()))) {
                         circularArray.set(i, false);
                     } else {
                        circularArray.set(i, edges[x][y]);
                     }
                }
            }
            return circularArray;
        }

        private List<CircularRange> toCircularRanges(List<Boolean> circularArray) {
            List<CircularRange> ranges = new ArrayList<>();
            if (circularArray.isEmpty()) return ranges;

            boolean lastValue = circularArray.get(0);
            int lastValueIndex = 0;
            for (int i = 1; i < circularArray.size(); i++) {
                if (circularArray.get(i) != lastValue) {
                    ranges.add(new CircularRange(lastValueIndex, i, lastValue));
                    lastValue = circularArray.get(i);
                    lastValueIndex = i;
                }
            }
            ranges.add(new CircularRange(lastValueIndex, circularArray.size(), lastValue));

            if (ranges.size() > 1 && ranges.get(0).value == ranges.get(ranges.size() - 1).value) {
                ranges.get(0).begin = ranges.get(ranges.size() - 1).begin - circularArray.size();
                ranges.remove(ranges.size() - 1);
            }
            return ranges;
        }
    }
}
