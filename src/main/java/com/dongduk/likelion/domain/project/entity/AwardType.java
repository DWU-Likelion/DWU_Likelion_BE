package com.dongduk.likelion.domain.project.entity;

import java.util.Arrays;
import java.util.List;

public enum AwardType {
    GRAND_PRIZE(true),
    TOP_EXCELLENCE(true),
    EXCELLENCE(true),
    SPECIAL_PRIZE(true),
    FINALIST(false),
    PRELIMINARY_QUALIFIED(false),
    OTHER_AWARD(true),
    OTHER_QUALIFICATION(false);

    private static final List<AwardType> PRIZE_TYPES = Arrays.stream(values())
            .filter(AwardType::isPrize)
            .toList();

    private final boolean prize;

    AwardType(boolean prize) {
        this.prize = prize;
    }

    public boolean isPrize() {
        return prize;
    }

    public static List<AwardType> prizeTypes() {
        return PRIZE_TYPES;
    }
}
