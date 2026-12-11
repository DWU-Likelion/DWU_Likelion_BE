package com.dongduk.likelion.domain.executive.dto;

import com.dongduk.likelion.domain.executive.entity.Executive;
import com.dongduk.likelion.domain.executive.entity.Position;
import com.dongduk.likelion.domain.executive.entity.Track;
import io.swagger.v3.oas.annotations.media.Schema;

public record ExecutiveResponse(
        long id,
        String name,
        @Schema(description = "기수 번호", example = "14") int generation,
        Track track,
        Position position,
        boolean trackLeader,
        @Schema(description = "운영진 역할 표시 문구", example = "대표 · FE 파트장") String roleLabel,
        @Schema(nullable = true, description = "프로필 사진이 없으면 null") String profileImageUrl,
        @Schema(description = "기수 내 표시 순서", example = "1") int displayOrder
) {
    public static ExecutiveResponse from(Executive executive) {
        Position position = executive.getPosition();
        Track track = executive.getTrack();
        boolean trackLeader = executive.isTrackLeader();
        return new ExecutiveResponse(
                executive.getId(), executive.getName(), executive.getGeneration().getNumber(),
                track, position, trackLeader, roleLabel(position, track, trackLeader),
                executive.getProfileImageUrl(), executive.getDisplayOrder());
    }

    private static String roleLabel(Position position, Track track, boolean trackLeader) {
        if (trackLeader) {
            String leadLabel = track + " 파트장";
            return position == Position.MEMBER ? leadLabel : position.getLabel() + " · " + leadLabel;
        }
        return position == Position.MEMBER ? track + " " + position.getLabel() : position.getLabel();
    }
}
