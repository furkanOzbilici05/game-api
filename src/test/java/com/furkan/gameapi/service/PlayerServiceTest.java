package com.furkan.gameapi.service;

import com.furkan.gameapi.dto.PlayerPatchRequest;
import com.furkan.gameapi.exception.PlayerNotFoundException;
import com.furkan.gameapi.model.Player;
import com.furkan.gameapi.repository.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    PlayerRepository playerRepository;

    @Mock
    private WeaponService weaponService;

    @InjectMocks
    private PlayerService playerService;

    @Test
    void getPlayerById_shouldReturnPlayer_whenPlayerExists() {
        Player player = new Player("Mage",100);
        player.setId(1);

        when(playerRepository.findById(1))
                .thenReturn(Optional.of(player));

        Player result = playerService.getPlayerById(1);

        assertEquals("Mage", result.getName());
        assertEquals(100, result.getHealth());
    }

    @Test
    void getPlayerById_shouldThrowException_whenPlayerDoesNotExist() {
        when(playerRepository.findById(3))
                .thenReturn(Optional.empty());

        assertThrows(PlayerNotFoundException.class, () -> playerService.getPlayerById(3));
    }

    @Test
    void healPlayer_shouldIncreaseHealth_whenAmountIsValid() {
        Player player = new Player("Mage", 100);
        player.setId(1);

        when(playerRepository.findById(1))
                .thenReturn(Optional.of(player));

        Player result = playerService.healPlayer(1, 50);
        assertEquals(150, result.getHealth());
        verify(playerRepository, times(1)).findById(1);
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void healPlayer_shouldThrowException_whenAmountIsInvalid() {

        assertThrows(
                IllegalArgumentException.class,
                () -> playerService.healPlayer(1, -1)
        );

        verifyNoInteractions(playerRepository);
    }

    @Test
    void patchPlayer_shouldUpdateOnlyName_whenOnlyNameIsProvided() {
        PlayerPatchRequest request = new PlayerPatchRequest();

        Player player = new Player("Mage", 100);
        player.setId(1);

        request.setName("Arch Mage");

        when(playerRepository.findById(1)).thenReturn(Optional.of(player));

        Player result = playerService.patchPlayer(1,request);

        assertEquals(100, result.getHealth());
        assertEquals("Arch Mage", result.getName());

        verify(playerRepository, times(1)).findById(1);
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void getAllPlayers_shouldReturnPageFromRepository() {

            Player mage = new Player("Mage", 100);
            mage.setId(1);

            Player warrior = new Player("Warrior", 150);
            warrior.setId(2);

        PageRequest pageable = PageRequest.of(0, 2);

        Page<Player> expectedPage = new PageImpl<>(List.of(mage,warrior), pageable, 2);

        when(playerRepository.findAllWithWeapon(pageable)).thenReturn(expectedPage);

        Page<Player> result = playerService.getAllPlayers(pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals("Mage", result.getContent().get(0).getName());

        verify(playerRepository).findAllWithWeapon(pageable);
    }

    @Test
    void getFilteredPlayers_shouldThrowExceptionWhenMinHealthIsNegative() {

        PageRequest pageable = PageRequest.of(0, 10);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> playerService.getFilteredPlayers(
                        null, -10, null, pageable
                )
        );

        assertEquals("Min health cannot be negative", exception.getMessage());

        verifyNoInteractions(playerRepository);
    }

    @Test
    void getFilteredPlayers_shouldThrowExceptionWhenMaxHealthIsNegative() {
        PageRequest pageable = PageRequest.of(0, 10);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> playerService.getFilteredPlayers(null,null,-10,pageable
                )
        );

        assertEquals("Max health cannot be negative", exception.getMessage());

        verifyNoInteractions(playerRepository);
    }

    @Test
    void getFilteredPlayers_shouldThrowExceptionWhenHealthRangeIsInvalid() {
        PageRequest pageable = PageRequest.of(0, 10);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> playerService.getFilteredPlayers(null,100,99,pageable
                )
        );

        assertEquals("Min health cannot be greater than max health" , exception.getMessage());

        verifyNoInteractions(playerRepository);
    }

    @Test
    void getFilteredPlayers_shouldReturnPageWhenFiltersAreNull() {
        Player mage = new Player("Mage", 100);
        mage.setId(1);

        Player warrior = new Player("Warrior", 150);
        warrior.setId(2);

        PageRequest pageable = PageRequest.of(0, 10);

        PageImpl<Player> expectedPage = new PageImpl<>(List.of(mage,warrior), pageable, 2);

        when(playerRepository.findFilteredPlayers(null, null, null, pageable)).thenReturn(expectedPage);
        Page<Player> result = playerService.getFilteredPlayers(null,null,null,pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals("Mage", result.getContent().get(0).getName());

        verify(playerRepository).findFilteredPlayers(null, null, null, pageable);
    }

    @Test
    void getPlayersByHealthRange_shouldThrowExceptionWhenRangeIsInvalid() {

        PageRequest pageable = PageRequest.of(0, 10);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> playerService.getPlayersByHealthRange(
                        300, 100, pageable
                )
        );

        assertEquals(
                "Min health cannot be greater than max health",
                exception.getMessage()
        );

        verifyNoInteractions(playerRepository);
    }
}
