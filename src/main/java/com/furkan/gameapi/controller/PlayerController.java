package com.furkan.gameapi.controller;

import com.furkan.gameapi.dto.PlayerCreateRequest;
import com.furkan.gameapi.dto.PlayerPatchRequest;
import com.furkan.gameapi.dto.PlayerResponse;
import com.furkan.gameapi.dto.PlayerUpdateRequest;
import com.furkan.gameapi.mapper.PlayerMapper;
import com.furkan.gameapi.model.Player;
import com.furkan.gameapi.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PlayerController {
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/players")
    public ResponseEntity<Page<PlayerResponse>> getPlayers(Pageable pageable){
        Page<Player> players = playerService.getAllPlayers(pageable);
        Page<PlayerResponse> responses = players.map(PlayerMapper::toResponse);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/players/search")
    public Player searchPlayer(@RequestParam String name){
        return playerService.getPlayerByName(name);
    }

    @GetMapping("/players/search-partial")
    public List<Player> searchPlayersByName(@RequestParam String name) {
        return playerService.searchPlayersByName(name);
    }
    @GetMapping("/players/{id}")
    public ResponseEntity<PlayerResponse> getPlayerById(@PathVariable int id) {
        Player player = playerService.getPlayerById(id);

        PlayerResponse response = PlayerMapper.toResponse(player);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/players/filter")
    public List<Player> filterPlayer(@RequestParam int minHealth) {
        return playerService.getPlayersByMinHealth(minHealth);
    }

    @GetMapping("/players/filter-range")
    public ResponseEntity<Page<PlayerResponse>> filterPlayersByHealthRange(
            @RequestParam int minHealth,
            @RequestParam int maxHealth,
            Pageable pageable) {

        Page<Player> players = playerService.getPlayersByHealthRange(
                minHealth,
                maxHealth,
                pageable);

        Page<PlayerResponse> responses =
                players.map(PlayerMapper::toResponse);

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/players/filter-advanced")
    public ResponseEntity<Page<PlayerResponse>> getFilteredPlayers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minHealth,
            @RequestParam(required = false) Integer maxHealth,
            Pageable pageable) {

        Page<Player> players = playerService.getFilteredPlayers(name,minHealth,maxHealth,pageable);

        Page<PlayerResponse> responses = players.map(PlayerMapper::toResponse);

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/players")
    public ResponseEntity<PlayerResponse> createPlayer(@RequestBody @Valid PlayerCreateRequest request){

        Player player = PlayerMapper.toEntity(request);

        Player createdPlayer = playerService.createPlayer(player);

        PlayerResponse response = PlayerMapper.toResponse(createdPlayer);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/players/{id}")
    public ResponseEntity<PlayerResponse> updatePlayer(@PathVariable int id, @RequestBody @Valid PlayerUpdateRequest request){
        Player player = PlayerMapper.toUpdate(request);
        Player updatedPlayer = playerService.updatePlayer(id,player);
        PlayerResponse response = PlayerMapper.toResponse(updatedPlayer);
        return ResponseEntity.ok(response);
    }

    @PutMapping("players/{playerId}/weapon/{weaponId}")
    public ResponseEntity<PlayerResponse> equipWeapon(@PathVariable int playerId, @PathVariable int weaponId){
        Player updatedPlayer = playerService.equipWeapon(playerId, weaponId);
        PlayerResponse response = PlayerMapper.toResponse(updatedPlayer);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/players/{id}")
    public ResponseEntity<PlayerResponse> patchPlayer(@PathVariable int id, @RequestBody @Valid PlayerPatchRequest request){
        Player patchedPlayer = playerService.patchPlayer(id, request);
        PlayerResponse response = PlayerMapper.toResponse(patchedPlayer);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/players/{id}")
    public ResponseEntity<Void> deletePlayer(@PathVariable int id) {
        playerService.deletePlayer(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/players/{playerId}/weapon")
    public ResponseEntity<PlayerResponse> unequipWeapon(@PathVariable int playerId){
        Player player = playerService.unequipWeapon(playerId);
        PlayerResponse response = PlayerMapper.toResponse(player);
        return ResponseEntity.ok(response);
    }

}
