package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.begruendung;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.common.BezirkUndWahlIDStapelart;
import java.util.Optional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.data.repository.CrudRepository;
import org.springframework.lang.NonNull;

public interface BegruendungRepository
    extends CrudRepository<Begruendung, BezirkUndWahlIDStapelart> {

  String CACHE = "BegruendungCACHE";

  @Override
  @NonNull Iterable<Begruendung> findAll();

  @Override
  @NonNull @CacheEvict(value = CACHE, key = "#p0")
  Optional<Begruendung> findById(@NonNull BezirkUndWahlIDStapelart id);

  @Override
  @CachePut(value = CACHE, key = "#p0.bezirkUndWahlIDStapelart")
  @NonNull <S extends Begruendung> S save(@NonNull S bedruendung);

  @Override
  @CacheEvict(value = CACHE, key = "#p0")
  void deleteById(@NonNull BezirkUndWahlIDStapelart bezirkUndWahlIDStapelart);

  @Override
  @CacheEvict(value = CACHE, key = "#p0.bezirkUndWahlIDStapelart")
  void delete(@NonNull Begruendung entity);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll(@NonNull Iterable<? extends Begruendung> entities);

  @Override
  @CacheEvict(value = CACHE, allEntries = true)
  void deleteAll();
}
