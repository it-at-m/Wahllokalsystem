package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.referendumvorlagen;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface ReferendumvorlageRepository extends CrudRepository<Referendumvorlage, UUID> {

  String CACHE = "WLSREFERENDUMVORSCHLAEGE_CACHE";

  @Override
  List<Referendumvorlage> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<Referendumvorlage> findById(UUID referendumvorlageId);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlID")
  <S extends Referendumvorlage> S save(S entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  <S extends Referendumvorlage> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(UUID referendumvorlageId);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.bezirkUndWahlID")
  void delete(Referendumvorlage entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Referendumvorlage> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
