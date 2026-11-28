package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementRepository extends JpaRepository<Achievement, Integer> {

    List<Achievement> findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc();

    List<Achievement> findAllByOrderByDisplayOrderAscIdAsc();
}
