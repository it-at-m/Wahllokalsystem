package de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.ungueltigewahlscheine;

import de.muenchen.oss.wahllokalsystem.basisdatenservice.domain.common.WahltagIdUndWahlbezirksart;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.repository.CrudRepository;

public interface UngueltigeWahlscheineRepository
    extends CrudRepository<UngueltigeWahlscheine, WahltagIdUndWahlbezirksart> {

  String CACHE = "UNGUELTIGEWS_CACHE";

  @Override
  Iterable<UngueltigeWahlscheine> findAll();

  @Override
  @Cacheable(value = CACHE, key = "#p0")
  Optional<UngueltigeWahlscheine> findById(WahltagIdUndWahlbezirksart wahltagIdUndWahlbezirksart);

  @Override
  @CachePut(value = CACHE, key = "#p0.wahltagIdUndWahlbezirksart")
  <S extends UngueltigeWahlscheine> S save(S ungueltigews);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(WahltagIdUndWahlbezirksart wahltagIdUndWahlbezirksart);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.wahltagIdUndWahlbezirksart")
  void delete(UngueltigeWahlscheine entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(Iterable<? extends UngueltigeWahlscheine> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
