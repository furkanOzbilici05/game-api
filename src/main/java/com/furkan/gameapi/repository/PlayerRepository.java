package com.furkan.gameapi.repository;

import com.furkan.gameapi.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Integer> {
    List<Player> findByHealthGreaterThan(int health);
    Optional<Player> findByName(String name);
    List<Player> findByNameContainingIgnoreCase(String name);

    @Query(
            value = "SELECT p FROM Player p LEFT JOIN FETCH p.weapon",
            countQuery = "SELECT COUNT(p) FROM Player p"
    )
    Page<Player> findAllWithWeapon(Pageable pageable);

    @Query(
            value = """
        SELECT p FROM Player p
        LEFT JOIN FETCH p.weapon
        WHERE p.health BETWEEN :minHealth AND :maxHealth
        """,
            countQuery = """
        SELECT COUNT(p) FROM Player p
        WHERE p.health BETWEEN :minHealth AND :maxHealth
        """
    )
    Page<Player> findByHealthRange(
            @Param("minHealth") int minHealth,
            @Param("maxHealth") int maxHealth,
            Pageable pageable
    );

    @Query(
            value = """
        SELECT p FROM Player p
        LEFT JOIN FETCH p.weapon
        WHERE (CAST(:name AS String) IS NULL
            OR LOWER(p.name) LIKE CONCAT('%', LOWER(CAST(:name AS String)), '%'))
        AND p.health >= COALESCE(:minHealth, p.health)
        AND p.health <= COALESCE(:maxHealth, p.health)
        """,
            countQuery = """
        SELECT COUNT(p) FROM Player p
        WHERE (CAST(:name AS String) IS NULL
            OR LOWER(p.name) LIKE CONCAT('%', LOWER(CAST(:name AS String)), '%'))
        AND p.health >= COALESCE(:minHealth, p.health)
        AND p.health <= COALESCE(:maxHealth, p.health)
        """
    )
    Page<Player> findFilteredPlayers(
            @Param("name") String name,
            @Param("minHealth") Integer minHealth,
            @Param("maxHealth") Integer maxHealth,
            Pageable pageable
    );



}
