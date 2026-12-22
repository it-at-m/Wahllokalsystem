package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.awerte;

import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface AWerteRepository extends CrudRepository<AWerte, BezirkUndWahlID> {

  String CACHE = "AWERTE_CACHE";

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<AWerte> findById(BezirkUndWahlID bezirkUndWahlID);

  List<AWerte> findByBezirkUndWahlID_WahlbezirkID(String wahlbezirkID);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlID")
  <S extends AWerte> S save(S aWerte);

  @Override
  <S extends AWerte> Iterable<S> saveAll(Iterable<S> entities);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(BezirkUndWahlID bezirkUndWahlID);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void delete(AWerte entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends AWerte> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
