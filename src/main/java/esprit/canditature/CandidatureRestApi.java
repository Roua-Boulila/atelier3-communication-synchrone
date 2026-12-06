package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.feignClient.CandidatClient;

import org.springframework.web.bind.annotation.*;
import esprit.canditature.dto.JobDto;
import esprit.canditature.feignClient.JobClient;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(CandidatClient candidatClient, JobClient jobClient) {
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    /**
     * GET http://localhost:8085/mic3/candidature/candidat/1
     * candidature -> (Eureka: where is CANDIDAT?) -> GET http://<instance>/mic1/candidates/1
     */
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") int id) {

        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobDto getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }



}
