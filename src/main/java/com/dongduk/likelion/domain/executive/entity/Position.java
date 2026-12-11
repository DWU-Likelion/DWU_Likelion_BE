package com.dongduk.likelion.domain.executive.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Position {
    PRESIDENT("대표"),
    VICE_PRESIDENT("부대표"),
    MEMBER("운영진");

    private final String label;
}
