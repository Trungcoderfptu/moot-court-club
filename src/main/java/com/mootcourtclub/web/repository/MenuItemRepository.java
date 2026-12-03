package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {

    /**
     * Toàn bộ menu trong một truy vấn (kèm mục cha) để dựng cây trong bộ nhớ, tránh N+1.
     */
    @Query("SELECT m FROM MenuItem m LEFT JOIN FETCH m.parent ORDER BY m.displayOrder ASC, m.id ASC")
    List<MenuItem> findAllWithParent();
}
