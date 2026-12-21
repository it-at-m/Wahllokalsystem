package de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.domain;

import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface UnterbrechungsUhrzeitRepository
    extends CrudRepository<UnterbrechungsUhrzeit, String> {

  String CACHE = "UnterbrechungsUhrzeitCACHE";

  @Override
  Iterable<UnterbrechungsUhrzeit> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<UnterbrechungsUhrzeit> findById(String wahlbezirkID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlbezirkID")
  <S extends UnterbrechungsUhrzeit> S save(S unterbrechungsUhrzeit);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(String wahlbezirkID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahlbezirkID")
  void delete(UnterbrechungsUhrzeit entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends UnterbrechungsUhrzeit> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
