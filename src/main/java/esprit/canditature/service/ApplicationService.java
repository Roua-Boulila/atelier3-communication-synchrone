package esprit.canditature.service;

import esprit.canditature.dto.ApplicationDetails;
import esprit.canditature.dto.ApplicationRequest;
import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobDto;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.NotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    // ---------- POST : règles 1 à 5 ----------
    public Application create(ApplicationRequest request) {
        // Règle 1 : le candidat doit exister (sinon 404)
        loadCandidate(request.candidateId());

        // Règle 2 : le job doit exister (sinon 404)
        JobDto job = loadJob(request.jobId());

        // Règle 3 : le job doit être disponible (sinon 409)
        if (!job.available()) {
            throw new ConflictException("Job " + request.jobId() + " is not available");
        }

        // Règle 4 : une seule candidature par candidat et par job (sinon 409)
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ConflictException("Candidate " + request.candidateId()
                    + " already applied to job " + request.jobId());
        }

        // Règle 5 : la date ne peut pas être dans le futur (sinon 400)
        LocalDate date = request.applicationDate() != null
                ? request.applicationDate()
                : LocalDate.now();
        checkNotInFuture(date);

        Application application = new Application();
        application.setCandidateId(request.candidateId());
        application.setJobId(request.jobId());
        application.setMotivation(request.motivation());
        application.setApplicationDate(date);
        return repository.save(application);
    }

    // ---------- GET liste (filtres optionnels) ----------
    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) {
            return repository.findByCandidateId(candidateId).stream()
                    .filter(a -> a.getJobId().equals(jobId))
                    .toList();
        }
        if (candidateId != null) {
            return repository.findByCandidateId(candidateId);
        }
        if (jobId != null) {
            return repository.findByJobId(jobId);
        }
        return repository.findAll();
    }

    // ---------- GET par id : enrichi avec 2 appels Feign ----------
    public ApplicationDetails findDetails(Long id) {
        Application application = findOrThrow(id);
        Candidate candidate = loadCandidate(application.getCandidateId());
        JobDto job = loadJob(application.getJobId());
        return new ApplicationDetails(application, candidate, job);
    }

    // ---------- PUT : modifier la motivation ou la date ----------
    public Application update(Long id, ApplicationUpdateRequest request) {
        Application application = findOrThrow(id);

        if (request.motivation() != null) {
            application.setMotivation(request.motivation());
        }
        if (request.applicationDate() != null) {
            checkNotInFuture(request.applicationDate());
            application.setApplicationDate(request.applicationDate());
        }
        return repository.save(application);
    }

    // ---------- DELETE ----------
    public void delete(Long id) {
        Application application = findOrThrow(id);
        repository.delete(application);
    }

    // ---------- méthodes privées ----------
    private Application findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Application " + id + " not found"));
    }

    private Candidate loadCandidate(Long candidateId) {
        try {
            return candidatClient.findById(candidateId.intValue());
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Candidate " + candidateId + " not found");
        }
    }

    private JobDto loadJob(Long jobId) {
        try {
            return jobClient.findById(jobId);
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Job " + jobId + " not found");
        }
    }

    private void checkNotInFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("applicationDate cannot be in the future");
        }
    }
}