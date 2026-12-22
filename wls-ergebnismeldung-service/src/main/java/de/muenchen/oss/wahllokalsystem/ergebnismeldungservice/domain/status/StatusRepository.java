package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.status;

import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface StatusRepository extends CrudRepository<Status, BezirkUndWahlID> {

  String CACHE = "StatusCACHE";

  @Override
  Iterable<Status> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Status> findById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlID")
  <S extends Status> S save(S status);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.bezirkUndWahlID")
  void delete(Status entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Status> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
