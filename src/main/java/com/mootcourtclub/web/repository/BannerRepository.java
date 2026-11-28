package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.Banner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Integer> {

    List<Banner> findTop5ByIsActiveTrueOrderByDisplayOrderAscIdAsc();

    List<Banner> findAllByOrderByDisplayOrderAscIdAsc();
}
