package com.mootcourtclub.web.service;

import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.util.CommonConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chỉ mục cây menu từ danh sách phẳng (đã sắp theo display_order, id). Mọi phép duyệt đều chặn
 * vòng lặp để dữ liệu hỏng trong CSDL không làm treo ứng dụng.
 */
public final class MenuTreeSupport {

    private final Map<Integer, MenuItem> byId = new LinkedHashMap<>();
    private final Map<Integer, List<MenuItem>> childrenByParent = new HashMap<>();
    private final List<MenuItem> roots = new ArrayList<>();

    private MenuTreeSupport(List<MenuItem> items) {
        items.forEach(item -> byId.put(item.getId(), item));
        for (MenuItem item : items) {
            Integer parentId = parentIdOf(item);
            if (parentId == null) {
                roots.add(item);
            } else {
                childrenByParent.computeIfAbsent(parentId, key -> new ArrayList<>()).add(item);
            }
        }
    }

    public static MenuTreeSupport of(List<MenuItem> items) {
        return new MenuTreeSupport(items);
    }

    public static Integer parentIdOf(MenuItem item) {
        return item.getParent() == null ? null : item.getParent().getId();
    }

    public MenuItem find(Integer id) {
        return byId.get(id);
    }

    public List<MenuItem> roots() {
        return roots;
    }

    public List<MenuItem> childrenOf(Integer id) {
        return childrenByParent.getOrDefault(id, List.of());
    }

    public List<MenuItem> siblingsOf(MenuItem item) {
        Integer parentId = parentIdOf(item);
        return parentId == null ? roots : childrenOf(parentId);
    }

    /**
     * Cấp của mục (cấp 1 là mục gốc). Chuỗi cha bị vòng lặp trả về cấp vượt giới hạn.
     */
    public int levelOf(Integer id) {
        Set<Integer> visited = new HashSet<>();
        int level = 0;
        MenuItem current = byId.get(id);
        while (current != null) {
            if (!visited.add(current.getId())) {
                return CommonConstants.MENU_MAX_DEPTH + 1;
            }
            level++;
            Integer parentId = parentIdOf(current);
            current = parentId == null ? null : byId.get(parentId);
        }
        return level;
    }

    /**
     * Chiều cao nhánh tính cả chính mục (mục không có con là 1).
     */
    public int heightOf(Integer id) {
        return heightOf(id, new HashSet<>());
    }

    private int heightOf(Integer id, Set<Integer> visited) {
        if (!visited.add(id)) {
            return 0;
        }
        int deepest = 0;
        for (MenuItem child : childrenOf(id)) {
            deepest = Math.max(deepest, heightOf(child.getId(), visited));
        }
        return deepest + 1;
    }

    /**
     * Toàn bộ con cháu, xếp theo thứ tự duyệt trước (cha đứng trước con).
     */
    public List<MenuItem> descendantsOf(Integer id) {
        List<MenuItem> result = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();
        visited.add(id);
        collectDescendants(id, visited, result);
        return result;
    }

    private void collectDescendants(Integer id, Set<Integer> visited, List<MenuItem> result) {
        for (MenuItem child : childrenOf(id)) {
            if (visited.add(child.getId())) {
                result.add(child);
                collectDescendants(child.getId(), visited, result);
            }
        }
    }

    /**
     * Mọi mục đi từ gốc theo thứ tự duyệt trước.
     */
    public List<MenuItem> preOrder() {
        List<MenuItem> result = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();
        for (MenuItem root : roots) {
            if (visited.add(root.getId())) {
                result.add(root);
                collectDescendants(root.getId(), visited, result);
            }
        }
        return result;
    }
}
