package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.ExecutiveMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExecutiveMemberRepository extends JpaRepository<ExecutiveMember, Integer> {

    List<ExecutiveMember> findByIsActiveTrueOrderByDisplayOrderAscIdAsc();

    List<ExecutiveMember> findAllByOrderByDisplayOrderAscIdAsc();
}
