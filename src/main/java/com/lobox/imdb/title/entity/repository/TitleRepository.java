package com.lobox.imdb.title.entity.repository;

import com.lobox.imdb.title.entity.Title;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface TitleRepository extends JpaRepository<Title, String> {

    @Query("""
                SELECT DISTINCT t
                FROM Title t
                JOIN FETCH t.directors d
                JOIN FETCH t.writers w
                WHERE d = w
                  AND SIZE(t.directors) = 1
                  AND SIZE(t.writers) = 1
            """)
    List<Title> findTitlesWithSameDirectorAndWriter();

    @Query("""
    SELECT t
    FROM Title t
    WHERE :actor1 MEMBER OF t.actors
      AND :actor2 MEMBER OF t.actors
""")
    List<Title> findTitlesWithBothActors(
            @Param("actor1") String actor1,
            @Param("actor2") String actor2
    );

    @Query("""
    SELECT t
    FROM Title t
    WHERE LOWER(t.genres) LIKE LOWER(CONCAT('%', :genre, '%'))
      AND t.startYear IS NOT NULL
    ORDER BY t.startYear ASC, t.averageRating DESC, t.numVotes DESC
""")
    List<Title> findTitlesByGenreOrdered(@Param("genre") String genre);


    @Query(value = """
        SELECT tconst, primary_title, start_year, average_rating, num_votes
        FROM (
            SELECT t.*,
                   ROW_NUMBER() OVER (
                       PARTITION BY start_year
                       ORDER BY average_rating DESC, num_votes DESC
                   ) AS rn
            FROM titles t
            WHERE LOWER(genres) LIKE LOWER(CONCAT('%', :genre, '%'))
              AND start_year IS NOT NULL
        ) sub
        WHERE rn = 1
        ORDER BY start_year ASC
    """, nativeQuery = true)
    List<Object[]> findBestTitlesPerYearByGenre(@Param("genre") String genre);
}
