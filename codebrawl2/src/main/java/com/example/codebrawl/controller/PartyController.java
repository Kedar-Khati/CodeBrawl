package com.example.codebrawl.controller;

import com.example.codebrawl.dto.CodeSubmission;
import com.example.codebrawl.service.PartyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/party")
public class PartyController{
    private final PartyService partyService;

    public PartyController(PartyService partyService) {
        this.partyService = partyService;
    }

    @GetMapping("/{partyId}")
    public ResponseEntity<?> getPartyById(@PathVariable String partyId){
        return partyService.getPartyById(partyId);
    }

    @PostMapping()
    public ResponseEntity<?> startParty(@RequestParam String hostName){
        String res = partyService.createParty(hostName);
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PutMapping("/{partyId}")
    public ResponseEntity<?> joinParty(@PathVariable String partyId,@RequestParam String playerName){
        return partyService.joinParty(partyId,playerName);
    }

    @PostMapping("/submit/{partyId}")
    public ResponseEntity<?> submitAnswer(@PathVariable String partyId, @RequestParam String playerName,
                                          @RequestParam int round, @RequestBody
                                          CodeSubmission codeSubmission){
        return partyService.submitAnswer(partyId,playerName,round,codeSubmission);
    }
}
