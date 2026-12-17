package de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.domain;

import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface FortsetzungsUhrzeitRepository extends CrudRepository<FortsetzungsUhrzeit, String> {

  String CACHE = "FortsetzungsUhrzeitCACHE";

  @Override
  Iterable<FortsetzungsUhrzeit> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<FortsetzungsUhrzeit> findById(String wahlbezirkID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlbezirkID")
  <S extends FortsetzungsUhrzeit> S save(S fortsetzungsUhrzeit);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(String wahlbezirkID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahlbezirkID")
  void delete(FortsetzungsUhrzeit entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends FortsetzungsUhrzeit> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
