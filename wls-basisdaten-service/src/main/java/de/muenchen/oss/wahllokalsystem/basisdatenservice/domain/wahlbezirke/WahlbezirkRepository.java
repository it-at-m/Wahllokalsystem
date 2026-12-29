package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlbezirke;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public interface WahlbezirkRepository extends CrudRepository<Wahlbezirk, String> {

  String CACHE = "WAHLBEZIRK_CACHE";

  void deleteByWahltag(LocalDate wahltag);

  boolean existsByWahltag(LocalDate wahltag);

  List<Wahlbezirk> findByWahltag(LocalDate wahltag);

  @Override
  List<Wahlbezirk> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Wahlbezirk> findById(String wahlbezirkID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlbezirkID")
  <S extends Wahlbezirk> S save(S entity);

  @Override
  <S extends Wahlbezirk> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(String wahlbezirkID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahlbezirkID")
  void delete(Wahlbezirk entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Wahlbezirk> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
