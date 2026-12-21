package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung.stimmzettel;

import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_ERFASSUNGSTEAM;
import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.stimmzettelerfassung.stimmzettel.StimmzettelRepository;
import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.stimmzettelerfassung.TeamBezirkUndWahlIDModel;
import de.muenchen.oss.wahllokalsystem.wls.common.security.domain.BezirkUndWahlID;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StimmzettelService {

  private final StimmzettelValidator stimmzettelValidator;
  private final StimmzettelModelMapper stimmzettelModelMapper;
  private final StimmzettelRepository stimmzettelRepository;

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param.wahlbezirkID(), authentication)"
          + " and ("
          + "@teamIDPermissionEvaluator.tokenUserteamIdMatches(#param.teamID(), authentication)"
          + " or "
          + AUTHORITY_WLS_WAHLVORSTAND
          + ")")
  public List<StimmzettelOfTeamModel> getStimmzettel(
      @P("param") final TeamBezirkUndWahlIDModel stimmzettelOwner) {
    stimmzettelValidator.validOrThrow(stimmzettelOwner);

    val entitiesFound =
        stimmzettelRepository.findByIdWahlbezirkIDAndIdWahlIDAndIdTeamID(
            stimmzettelOwner.wahlbezirkID(), stimmzettelOwner.wahlID(), stimmzettelOwner.teamID());
    return entitiesFound.stream().map(stimmzettelModelMapper::toModel).toList();
  }

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param.wahlbezirkID(), authentication)"
          + " and ("
          + "@teamIDPermissionEvaluator.tokenUserteamIdMatches(#param.teamID(), authentication)"
          + " or "
          + AUTHORITY_WLS_WAHLVORSTAND
          + ")")
  @Transactional
  public void saveStimmzettel(
      @P("param") final TeamBezirkUndWahlIDModel stimmzettelOwner,
      final List<StimmzettelOfTeamModel> stimmzettelToSave) {
    stimmzettelValidator.validOrThrow(stimmzettelOwner);
    stimmzettelValidator.validOrThrow(stimmzettelToSave);

    stimmzettelRepository.deleteByIdWahlbezirkIDAndIdWahlIDAndIdTeamID(
        stimmzettelOwner.wahlbezirkID(), stimmzettelOwner.wahlID(), stimmzettelOwner.teamID());

    val entitiesToSave =
        stimmzettelToSave.stream()
            .map(stimmzettel -> stimmzettelModelMapper.toEntity(stimmzettelOwner, stimmzettel))
            .toList();
    stimmzettelRepository.saveAll(entitiesToSave);
  }

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ERFASSUNGSTEAM
          + ")"
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param.wahlbezirkID(), authentication)"
          + " and ("
          + "@teamIDPermissionEvaluator.tokenUserteamIdMatches(#param.teamID(), authentication)"
          + " or "
          + AUTHORITY_WLS_WAHLVORSTAND
          + ")")
  @Transactional
  public void saveStimmzettel(
      @P("param") final TeamBezirkUndWahlIDModel stimmzettelOwner,
      final StimmzettelOfTeamModel stimmzettelToSave) {
    stimmzettelValidator.validOrThrow(stimmzettelOwner);
    stimmzettelValidator.validOrThrow(stimmzettelToSave);

    val entityToSave = stimmzettelModelMapper.toEntity(stimmzettelOwner, stimmzettelToSave);
    stimmzettelRepository.save(entityToSave);
  }

  @PreAuthorize(
      AUTHORITY_WLS_WAHLVORSTAND
          + " and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#param.getWahlbezirkID(), authentication)")
  public int getAnzahlStimmzettel(@P("param") final BezirkUndWahlID bezirkUndWahlID) {
    stimmzettelValidator.validOrThrow(bezirkUndWahlID);

    return stimmzettelRepository.countByIdWahlbezirkIDAndIdWahlID(
        bezirkUndWahlID.getWahlbezirkID(), bezirkUndWahlID.getWahlID());
  }
}
