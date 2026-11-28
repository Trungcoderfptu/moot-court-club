package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.ClubSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ClubSettingRepository extends JpaRepository<ClubSetting, String> {

    List<ClubSetting> findBySettingKeyIn(Collection<String> keys);
}
