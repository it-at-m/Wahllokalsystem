package de.muenchen.oss.wahllokalsystem.wahlvorbereitungservice.domain;

import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface UrnenwahlVorbereitungRepository
    extends CrudRepository<UrnenwahlVorbereitung, String> {

  String CACHE = "UrnenwahlVorbereitungCACHE";

  @Override
  Iterable<UrnenwahlVorbereitung> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<UrnenwahlVorbereitung> findById(String wahlbezirkID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlbezirkID")
  <S extends UrnenwahlVorbereitung> S save(S urnenwahlVorbereitung);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(String wahlbezirkID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahlbezirkID")
  void delete(UrnenwahlVorbereitung entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends UrnenwahlVorbereitung> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
