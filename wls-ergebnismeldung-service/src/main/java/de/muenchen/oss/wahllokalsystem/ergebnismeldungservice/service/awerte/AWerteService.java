package de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.service.awerte;

import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_ADMIN;
import static de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.security.AuthorityExpressions.AUTHORITY_WLS_WAHLVORSTAND;

import de.muenchen.oss.wahllokalsystem.ergebnismeldungservice.domain.awerte.AWerteRepository;
import de.muenchen.oss.wahllokalsystem.wls.common.exception.util.ExceptionFactory;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AWerteService extends AbstractAWerteService {

  private final AsyncAWerteService asyncAWerteService;

  public AWerteService(
      AWerteRepository aWerteRepository,
      AWerteValidator aWerteValidator,
      AWerteModelMapper aWerteModelMapper,
      AWerteClient aWerteClient,
      ExceptionFactory exceptionFactory,
      AsyncAWerteService asyncAWerteService) {
    super(aWerteRepository, aWerteValidator, aWerteModelMapper, aWerteClient, exceptionFactory);
    this.asyncAWerteService = asyncAWerteService;
  }

  @PreAuthorize(
      "("
          + AUTHORITY_WLS_WAHLVORSTAND
          + " OR "
          + AUTHORITY_ADMIN
          + ")"
          + "and @bezirkIdPermissionEvaluator.tokenUserBezirkIdMatches(#wahlbezirkID, authentication)")
  public List<AWerteModel> getAWerte(@P("wahlbezirkID") String wahlbezirkID) {
    return super.getAWerte(wahlbezirkID);
  }

  @PreAuthorize(AUTHORITY_ADMIN)
  public void initialiseAWerte(List<String> wahlbezirkIDs) {
    asyncAWerteService.initialiseAWerte(wahlbezirkIDs);
  }
}
