package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.wahlen;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface WahlRepository extends CrudRepository<Wahl, String> {

  String CACHE = "WAHL_CACHE";

  @Override
  List<Wahl> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Wahl> findById(String wahlID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlID")
  <S extends Wahl> S save(S entity);

  @Override
  <S extends Wahl> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(String wahlID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahlID")
  void delete(Wahl entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Wahl> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();

  List<Wahl> findByWahltagOrderByReihenfolge(LocalDate wahltag);

  boolean existsByWahltag(LocalDate wahltag);
}
