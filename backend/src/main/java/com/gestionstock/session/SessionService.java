package com.gestionstock.session;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;
import com.gestionstock.exception.ResourceNotFoundException;
import com.gestionstock.security.SecurityUtils;
import com.gestionstock.formation.Formation;
import com.gestionstock.formation.FormationRepository;
import com.gestionstock.formateur.Formateur;
import com.gestionstock.formateur.FormateurRepository;
import com.gestionstock.salle.Salle;
import com.gestionstock.salle.SalleRepository;
import com.gestionstock.etudiant.Etudiant;
import com.gestionstock.etudiant.EtudiantRepository;
import com.gestionstock.etudiant.EtudiantResponseDTO;
import com.gestionstock.etudiant.EtudiantMapper;
import com.gestionstock.inscription.Inscription;
import com.gestionstock.inscription.InscriptionRepository;
import com.gestionstock.inscription.InscriptionResponseDTO;
import com.gestionstock.inscription.InscriptionMapper;
import com.gestionstock.evaluation.Evaluation;
import com.gestionstock.evaluation.EvaluationRepository;
import com.gestionstock.evaluation.EvaluationResponseDTO;
import com.gestionstock.evaluation.EvaluationMapper;
import com.gestionstock.paiement.Paiement;
import com.gestionstock.paiement.PaiementRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class SessionService {

    private static final String SESSION_NOT_FOUND = "Session not found with id: ";

    private final SessionRepository repository;
    private final SessionMapper     mapper;
    private final SecurityUtils securityUtils;
    private final FormationRepository formationRepository;
    private final FormateurRepository formateurRepository;
    private final SalleRepository salleRepository;
    private final EtudiantRepository etudiantRepository;
    private final EtudiantMapper etudiantMapper;
    private final InscriptionRepository inscriptionRepository;
    private final InscriptionMapper inscriptionMapper;
    private final EvaluationRepository evaluationRepository;
    private final EvaluationMapper evaluationMapper;
    private final PaiementRepository paiementRepository;

    private java.util.stream.Stream<Session> accessibleStream() {
        if (securityUtils.isAdmin()) return repository.findAll().stream();
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return java.util.stream.Stream.empty();
        return repository.findAll().stream()
                .filter(e ->
                    currentUser.equals(e.getCreatedBy())
                    || (e.getFormateur() != null && currentUser.equals(e.getFormateur().getUsername()))
                    || (e.getEtudiants() != null && e.getEtudiants().stream().anyMatch(a -> currentUser.equals(a.getUsername())))
                );
    }

    private void checkOwnership(Session entity, String message) {
        if (securityUtils.isAdmin()) return;
        final String currentUser = securityUtils.getConnectedUsername();
        if (currentUser == null) return;
        if (!(entity.getCreatedBy() != null
                    && currentUser.equals(entity.getCreatedBy())
                    || (entity.getFormateur() != null && currentUser.equals(entity.getFormateur().getUsername()))
                    || (entity.getEtudiants() != null && entity.getEtudiants().stream().anyMatch(a -> currentUser.equals(a.getUsername()))))) {
            throw new org.springframework.security.access.AccessDeniedException(message);
        }
    }

    @Transactional(readOnly = true)
    public List<SessionResponseDTO> findAll() {
        return accessibleStream()
                .map(entity -> {
                    SessionResponseDTO dto = mapper.toResponseDTO(entity);
                    dto.setCoutTotal(calculateCoutTotal(entity.getId()));
                    return dto;
                }).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return accessibleStream().count();
    }

    @Transactional(readOnly = true)
    public SessionResponseDTO findById(Long id) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SESSION_NOT_FOUND + id));
        checkOwnership(entity, "Accès refusé");
        SessionResponseDTO dto = mapper.toResponseDTO(entity);
        dto.setCoutTotal(calculateCoutTotal(id));
        return dto;
    }

    public SessionResponseDTO create(SessionCreateDTO dto) {
        Session entity = mapper.toEntity(dto);
        if (!securityUtils.isAdmin()) {
            entity.setCreatedBy(securityUtils.getConnectedUsername());
        }
        return mapper.toResponseDTO(repository.save(entity));
    }

    public SessionResponseDTO update(Long id, SessionUpdateDTO dto) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SESSION_NOT_FOUND + id));
        checkOwnership(entity, "Vous ne pouvez modifier que vos propres données");
        mapper.updateEntity(entity, dto);
        return mapper.toResponseDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SESSION_NOT_FOUND + id));
        checkOwnership(entity, "Vous ne pouvez supprimer que vos propres données");
        etudiantRepository.findAll().forEach(owner -> {
            if (owner.getSessions() != null) {
                owner.getSessions().removeIf(e -> e.getId().equals(id));
                etudiantRepository.save(owner);
            }
        });
        if (entity.getInscriptions() != null && !entity.getInscriptions().isEmpty()) {
            inscriptionRepository
                    .deleteAll(entity.getInscriptions());
        }
        if (entity.getEvaluations() != null && !entity.getEvaluations().isEmpty()) {
            evaluationRepository
                    .deleteAll(entity.getEvaluations());
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<SessionResponseDTO> findByFormationId(Long formationId) {
        return repository.findByFormationId(formationId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SessionResponseDTO> findByFormateurId(Long formateurId) {
        return repository.findByFormateurId(formateurId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SessionResponseDTO> findBySalleId(Long salleId) {
        return repository.findBySalleId(salleId)
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EtudiantResponseDTO> findEtudiantsBySessionId(Long id) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SESSION_NOT_FOUND + id));
        return entity.getEtudiants()
                .stream()
                .map(etudiantMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponseDTO> findInscriptionsBySessionId(Long id) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SESSION_NOT_FOUND + id));
        return entity.getInscriptions()
                .stream()
                .map(inscriptionMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EvaluationResponseDTO> findEvaluationsBySessionId(Long id) {
        Session entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SESSION_NOT_FOUND + id));
        return entity.getEvaluations()
                .stream()
                .map(evaluationMapper::toResponseDTO)
                .toList();
    }

    public Double calculateCoutTotal(Long id) {
        if (!repository.existsById(id))
            throw new ResourceNotFoundException(
                    SESSION_NOT_FOUND + id);

        List<Inscription> step0 = inscriptionRepository.findBySessionId(id);
        if (step0 == null || step0.isEmpty()) return 0.0;

        return step0.stream()
                .flatMap(e -> {
                    List<Paiement> sub = paiementRepository.findByInscriptionId(e.getId());
                    return sub != null ? sub.stream() : java.util.stream.Stream.empty();
                })
                .filter(e -> e.getMontant() != null)
                .mapToDouble(e -> e.getMontant())
                .sum();
    }
}
