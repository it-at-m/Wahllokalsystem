package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelumschlaege;

import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface StimmzettelumschlaegeRepository
    extends CrudRepository<Stimmzettelumschlaege, BezirkUndWahlID> {

  String CACHE = "STIMMZETTELUMSCHLAEGE_CACHE";

  @Override
  Iterable<Stimmzettelumschlaege> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Stimmzettelumschlaege> findById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlID")
  <S extends Stimmzettelumschlaege> S save(S stimmzettelumschlaege);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.bezirkUndWahlID")
  void delete(Stimmzettelumschlaege entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Stimmzettelumschlaege> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
