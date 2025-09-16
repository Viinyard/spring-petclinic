package org.springframework.samples.petclinic.dinosaur;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository class for <code>Dinosaur</code> domain objects.
 *
 * @author Your Name
 */
@Repository
public interface DinosaurRepository extends JpaRepository<Dinosaur, Integer> {

	/**
	 * Retrieve all {@link Dinosaur}s from the data store.
	 * @return a List of {@link Dinosaur}s.
	 */
	@Query("SELECT d FROM Dinosaur d ORDER BY d.name")
	List<Dinosaur> findDinosaurs();

	/**
	 * Retrieve {@link Dinosaur}s whose name starts with the given string.
	 * @param name The name to search for.
	 * @return a List of {@link Dinosaur}s whose name starts with the given string.
	 */
	List<Dinosaur> findByNameStartingWith(String name);

	/**
	 * Retrieve {@link Dinosaur}s whose name starts with the given string with pagination.
	 * @param name The name to search for.
	 * @param pageable The pagination information.
	 * @return a Page of {@link Dinosaur}s whose name starts with the given string.
	 */
	@Query("SELECT d FROM Dinosaur d WHERE d.name LIKE CONCAT(:name, '%')")
	Page<Dinosaur> findByNameStartingWith(@Param("name") String name, Pageable pageable);

}
