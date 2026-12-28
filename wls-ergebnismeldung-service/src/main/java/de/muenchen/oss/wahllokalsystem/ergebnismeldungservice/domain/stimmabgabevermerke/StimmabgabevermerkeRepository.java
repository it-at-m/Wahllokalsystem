package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmabgabevermerke;

import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.lang.NonNull;

public interface StimmabgabevermerkeRepository
    extends CrudRepository<Stimmabgabevermerke, BezirkUndWahlIDUndWaehlerverzeichnisnummer> {

  String CACHE = "STIMMABGABEVERMERKE_CACHE";

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Stimmabgabevermerke> findById(BezirkUndWahlIDUndWaehlerverzeichnisnummer id);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlIDUndWaehlerverzeichnisnummer")
  @NonNull <S extends Stimmabgabevermerke> S save(@NonNull S stimmabgabevermerke);

  @Override
  <S extends Stimmabgabevermerke> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(BezirkUndWahlIDUndWaehlerverzeichnisnummer id);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.bezirkUndWahlIDUndWaehlerverzeichnisnummer")
  void delete(Stimmabgabevermerke entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Stimmabgabevermerke> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
