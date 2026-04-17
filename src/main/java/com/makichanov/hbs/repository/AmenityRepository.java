package com.makichanov.hbs.repository;

import com.makichanov.hbs.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Long> {

    @Query("SELECT a FROM Amenity a WHERE a.name IN :names")
    List<Amenity> findByNameIn(@Param("names") Collection<String> names);
}
