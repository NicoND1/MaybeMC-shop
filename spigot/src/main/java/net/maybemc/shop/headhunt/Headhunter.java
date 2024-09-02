package net.maybemc.shop.headhunt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Nico_ND1
 */
public class Headhunter {
    private Map<String, List<Integer>> componentIds;
    private Map<String, List<Integer>> newComponentIds;

    private List<String> collectedComponents;
    private List<String> newCollectedComponents;

    public Headhunter(Map<String, List<Integer>> componentIds, List<String> collectedComponents) {
        this.componentIds = new HashMap<>(componentIds);
        this.newComponentIds = new HashMap<>();

        this.collectedComponents = new ArrayList<>(collectedComponents);
        this.newCollectedComponents = new ArrayList<>();
    }

    public int countCollectedHeads(String componentName) {
        List<Integer> ids = componentIds.get(componentName);
        return ids == null ? 0 : ids.size();
    }

    public int countTotalCollectedHeads() {
        return componentIds.values().stream().mapToInt(List::size).sum();
    }

    public boolean hasCollectedHead(String componentName, int id) {
        List<Integer> ids = componentIds.get(componentName);
        if (ids == null) {
            return false;
        }
        return ids.contains(id);
    }

    public void collectHead(String componentName, int id) {
        List<Integer> ids = componentIds.computeIfAbsent(componentName, k -> new ArrayList<>());
        ids.add(id);

        List<Integer> newIds = newComponentIds.computeIfAbsent(componentName, k -> new ArrayList<>());
        newIds.add(id);
    }

    public boolean hasCollectedComponent(String componentName) {
        return collectedComponents.contains(componentName);
    }

    public void collectComponent(String componentName) {
        collectedComponents.add(componentName);
        newCollectedComponents.add(componentName);
    }

    public Map<String, List<Integer>> getNewComponentIds() {
        return newComponentIds;
    }

    public List<String> getNewCollectedComponents() {
        return newCollectedComponents;
    }

    public void onPublish() {
        newComponentIds.clear();
        newCollectedComponents.clear();
    }
}
