package com.example.altastore.service;
import com.example.altastore.entity.Category;
import java.util.*;

public class CategoryBuilder {
    public record Node(Long id, String name, List<Node> children) {}
    public record Option(Long id, String name) {}

    public static List<Option> buildOptions(List<Category> categories) {
        List<Option> options = new ArrayList<>();
        for (Node root : buildHierarchy(categories)) {
            addOptions(root, "", options, new HashSet<>());
        }
        return options;
    }

    private static void addOptions(Node node, String prefix, List<Option> options, Set<Long> visited) {
        if (!visited.add(node.id())) return;
        options.add(new Option(node.id(), prefix + node.name()));
        for (Node child : node.children()) {
            addOptions(child, prefix + "— ", options, visited);
        }
    }

    public static List<Node> buildHierarchy(List<Category> categories) {
        Map<Long, Node> map = new LinkedHashMap<>();
        List<Node> parents = new ArrayList<>();
        for (Category c : categories)
            map.put(c.getCategoryId(), new Node(c.getCategoryId(), c.getCategoryName(), new ArrayList<>()));
        for (Category c : categories) {
            Node node = map.get(c.getCategoryId());
            if (c.getParentCategory() == null) parents.add(node);
            else {
                Node parent = map.get(c.getParentCategory().getCategoryId());
                if (parent != null) parent.children().add(node);
                else parents.add(node);
            }
        }
        return parents;
    }
}
