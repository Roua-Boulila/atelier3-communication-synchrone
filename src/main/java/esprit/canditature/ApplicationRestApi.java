package esprit.canditature;

import esprit.canditature.dto.ApplicationDetails;
import esprit.canditature.dto.ApplicationRequest;
import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.entity.Application;
import esprit.canditature.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature/applications")
public class ApplicationRestApi {

    private final ApplicationService service;

    public ApplicationRestApi(ApplicationService service) {
        this.service = service;
    }

    // GET /mic3/candidature/applications?candidateId=1&jobId=2 (filtres optionnels)
    @GetMapping
    public List<Application> findAll(@RequestParam(required = false) Long candidateId,
                                     @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    // GET /mic3/candidature/applications/{id} : candidature + candidat + job
    @GetMapping("/{id}")
    public ApplicationDetails findById(@PathVariable Long id) {
        return service.findDetails(id);
    }

    // POST : postuler (règles 1 à 5) -> 201 + en-tête Location
    @PostMapping
    public ResponseEntity<Application> create(@Valid @RequestBody ApplicationRequest request) {
        Application created = service.create(request);
        URI location = URI.create("/mic3/candidature/applications/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    // PUT : modifier la motivation ou la date
    @PutMapping("/{id}")
    public Application update(@PathVariable Long id,
                              @RequestBody ApplicationUpdateRequest request) {
        return service.update(id, request);
    }

    // DELETE : retirer une candidature -> 204 sans corps
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}