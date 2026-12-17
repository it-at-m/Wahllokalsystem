package de.muenchen.oss.wahllokalsystem.monitoringservice.domain.waehleranzahl;

import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface WaehleranzahlRepository extends CrudRepository<Waehleranzahl, BezirkUndWahlID> {

  String CACHE = "WAEHLERANZAHL_CACHE";

  @Override
  Iterable<Waehleranzahl> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Waehleranzahl> findById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlID")
  <S extends Waehleranzahl> S save(S waehleranzahl);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.bezirkUndWahlID")
  void delete(Waehleranzahl entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Waehleranzahl> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
