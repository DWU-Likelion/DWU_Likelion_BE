package com.dongduk.likelion.domain.executive.service;

import com.dongduk.likelion.domain.executive.dto.ExecutiveResponse;
import com.dongduk.likelion.domain.executive.entity.Executive;
import com.dongduk.likelion.domain.executive.entity.Position;
import com.dongduk.likelion.domain.executive.entity.Track;
import com.dongduk.likelion.domain.executive.repository.ExecutiveRepository;
import com.dongduk.likelion.domain.generation.entity.Generation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExecutiveServiceTest {

    @Mock
    private ExecutiveRepository executiveRepository;

    @InjectMocks
    private ExecutiveService executiveService;

    @ParameterizedTest
    @CsvSource({
        "PRESIDENT, FE, true, 대표 · FE 파트장",
        "VICE_PRESIDENT, PD, true, 부대표 · PD 파트장",
        "MEMBER, BE, true, BE 파트장",
        "MEMBER, FE, false, FE 운영진",
        "PRESIDENT, BE, false, 대표",
        "VICE_PRESIDENT, PD, false, 부대표"
    })
    void mapsTheRoleLabel(Position position, Track track, boolean leader, String label) {
        Generation generation = mock(Generation.class);
        when(generation.getNumber()).thenReturn(14);
        Executive executive = mock(Executive.class);
        when(executive.getId()).thenReturn(1L);
        when(executive.getGeneration()).thenReturn(generation);
        when(executive.getPosition()).thenReturn(position);
        when(executive.getTrack()).thenReturn(track);
        when(executive.isTrackLeader()).thenReturn(leader);
        when(executiveRepository.findForDisplay(14)).thenReturn(List.of(executive));

        assertThat(executiveService.findAll(14)).singleElement()
                .extracting(ExecutiveResponse::roleLabel)
                .isEqualTo(label);
    }

    @Test
    void returnsAnEmptyListWhenRepositoryHasNoMatchingRows() {
        when(executiveRepository.findForDisplay(null)).thenReturn(List.of());

        assertThat(executiveService.findAll(null)).isEmpty();
    }
}
