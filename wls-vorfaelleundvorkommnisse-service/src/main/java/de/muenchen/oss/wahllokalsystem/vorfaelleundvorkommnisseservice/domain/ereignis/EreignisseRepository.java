package de.muenchen.oss.wahllokalsystem.vorfaelleundvorkommnisseservice.domain.ereignis;

import java.util.Optional;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

public interface EreignisseRepository extends CrudRepository<Ereignisse, UUID> {

  String CACHE = "EreignisCACHE";

  @Override
  Iterable<Ereignisse> findAll();

  @Cacheable(value = CACHE, key = "#p0")
  Optional<Ereignisse> findByWahlbezirkID(String wahlbezirkID);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlbezirkID")
  <S extends Ereignisse> S save(S ereignisse);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahlbezirkID")
  <S extends Ereignisse> Iterable<S> saveAll(Iterable<S> iterable);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(UUID id);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahlbezirkID")
  void delete(Ereignisse entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends Ereignisse> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();

  @CacheEvict(value = CACHE, allEntries = true)
  @Transactional
  void deleteByWahlbezirkID(String wahlbezirkID);
}
