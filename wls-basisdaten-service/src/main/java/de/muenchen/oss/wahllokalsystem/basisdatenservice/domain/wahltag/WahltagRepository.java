package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahltag;

import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public interface WahltagRepository extends CrudRepository<Wahltag, String> {

  String CACHE = "WAHLTAG_CACHE";

  @Override
  List<Wahltag> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Wahltag> findById(String wahltagID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahltagID")
  <S extends Wahltag> S save(S entity);

  @Override
  <S extends Wahltag> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(String wahltagID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahltagID")
  void delete(Wahltag entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Wahltag> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();

  List<Wahltag> findAllByOrderByWahltagAsc();
}
