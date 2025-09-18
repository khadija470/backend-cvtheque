package com.aconids.cvtheque.user.services.impl;
import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.UtilisateurMapper;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.iam.IamScimClient;
import com.aconids.cvtheque.iam.services.interfaces.IamService;
import com.aconids.cvtheque.user.model.Utilisateur;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UtilisateurServiceImpl implements IUtilisateurService {

    private final UtilisateurRepository repo;
    private final UtilisateurMapper mapper;
    //private final IamScimClient iam;
    private final IamService iam;

    @Override
    @Transactional
    public ResponseUtilisateurDto createUser(RequestUtilisateurDto dto) {
        if (repo.existsByEmailIgnoreCase(dto.email()))
            throw new DomainException("utilisateur.duplicate.email");
        repo.findByMatricule(dto.matricule()).ifPresent(u -> { throw new DomainException("utilisateur.duplicate.matricule"); });

        // 1) IAM: création
        String iamId = iam.createRemoteUser(
                dto.matricule(), dto.prenom(), dto.nom(),
                dto.email().toLowerCase(), dto.telephone()
        );

        // 2) IAM: assignation rôle(s) — utilise op: "add"
        try {
        if (dto.roleName() != null && !dto.roleName().isBlank()) {
                iam.addUserToRole(dto.matricule(), dto.roleName());
            }
        } catch (DomainException e) {
            // compensation IAM si l’assignation échoue
            iam.deleteRemoteUserById(iamId);
            throw e;
        }

        // 3) DB: persist uniquement après IAM OK
        try {
            Utilisateur entity = Utilisateur.builder()
                    .matricule(dto.matricule())
                    .prenom(dto.prenom())
                    .nom(dto.nom())
                    .email(dto.email().toLowerCase())
                    .telephone(dto.telephone())
                    .idService(dto.idService())
                    .dateNaissance(dto.dateNaissance())
                    .actif(true)
                    .build();
            Utilisateur saved = repo.save(entity);
            return new ResponseUtilisateurDto(
                    saved.getId(),
                    saved.getPrenom(),
                    saved.getNom(),
                    saved.getEmail(),
                    saved.getTelephone(),
                    saved.getMatricule(),
                    dto.roleName()
            );
        } catch (Exception dbEx) {
            // compensation IAM si la DB échoue
            iam.deleteRemoteUserById(iamId);
            throw new DomainException("utilisateur.create.failed");
        }
    }

    @Override
    public void activateOrdeactivate(String matricule,boolean enabled) {
        iam.setEnabled(matricule, enabled);
        repo.findByMatricule(matricule).ifPresent(u -> {
            boolean before = u.isActif();
            u.setActif(enabled);
            try {
                repo.save(u);
            } catch (Exception e) {
                // rollback IAM best-effort
                try { iam.setEnabled(matricule, before); } catch (Exception ignored) {}
                throw new DomainException("utilisateur.status.update.failed");
            }
        });
    }

}
