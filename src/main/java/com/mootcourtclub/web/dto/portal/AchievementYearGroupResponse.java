package com.mootcourtclub.web.dto.portal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Presentation DTO grouping achievements by year while preserving their sort order.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AchievementYearGroupResponse {

    private String year;
    @Builder.Default
    private List<AchievementResponse> items = new ArrayList<>();

    /**
     * Groups a pre-sorted list of achievements by {@code achievedYear}.
     *
     * @param achievements achievements sorted in desired display order
     * @return immutable list of year groups preserving insertion order
     */
    public static List<AchievementYearGroupResponse> fromList(List<AchievementResponse> achievements) {
        if (achievements == null || achievements.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, List<AchievementResponse>> grouped = new LinkedHashMap<>();
        for (AchievementResponse item : achievements) {
            if (item == null) {
                continue;
            }
            String rawYear = item.getAchievedYear();
            String normalizedYear = rawYear != null ? rawYear.trim() : "";
            grouped.computeIfAbsent(normalizedYear, ignored -> new ArrayList<>()).add(item);
        }
        List<AchievementYearGroupResponse> result = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<AchievementResponse>> entry : grouped.entrySet()) {
            result.add(AchievementYearGroupResponse.builder()
                    .year(entry.getKey())
                    .items(Collections.unmodifiableList(entry.getValue()))
                    .build());
        }
        return Collections.unmodifiableList(result);
    }
}
