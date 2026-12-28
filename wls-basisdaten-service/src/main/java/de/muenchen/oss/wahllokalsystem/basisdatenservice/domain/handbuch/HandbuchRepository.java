package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.handbuch;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahltagIdUndWahlbezirksart;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface HandbuchRepository extends CrudRepository<Handbuch, WahltagIdUndWahlbezirksart> {

  String CACHE = "HANDBUCH_CACHE";

  @Override
  Iterable<Handbuch> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Handbuch> findById(WahltagIdUndWahlbezirksart wahltagIdUndWahlbezirksart);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahltagIdUndWahlbezirksart")
  <S extends Handbuch> S save(S handbuch);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(WahltagIdUndWahlbezirksart wahltagIdUndWahlbezirksart);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahltagIdUndWahlbezirksart")
  void delete(Handbuch entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Handbuch> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
