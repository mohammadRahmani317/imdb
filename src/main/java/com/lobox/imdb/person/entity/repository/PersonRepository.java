package com.lobox.imdb.person.entity.repository;

import com.lobox.imdb.person.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface PersonRepository extends JpaRepository<Person, String> {
    @Query("""
                SELECT p
                FROM Person p
                WHERE p.nconst IN :nconstList
                  AND p.isAlive = true
            """)
    List<Person> findAliveNconsts(Set<String> nconstList);
}
