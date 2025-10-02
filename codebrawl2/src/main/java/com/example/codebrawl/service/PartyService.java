package com.example.codebrawl.service;

import com.example.codebrawl.dto.CodeSubmission;
import com.example.codebrawl.model.Party;
import com.example.codebrawl.model.Question;
import com.example.codebrawl.repositories.QuestionRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PartyService {
    private final RedisTemplate<String, Party> redisTemplate;
    private final QuestionService questionService;
    private final QuestionRepository questionRepository;
    private static final String PREFIX = "party:";
    private final CodeExecutorService codeExecutorService;

    public PartyService(RedisTemplate<String,Party> redisTemplate, QuestionService questionService, QuestionRepository questionRepository,CodeExecutorService codeExecutorService) {
        this.redisTemplate = redisTemplate;
        this.questionService = questionService;
        this.questionRepository = questionRepository;
        this.codeExecutorService = codeExecutorService;
    }

    public String generatePartyId(){
        String key = "";
        do{
            key = UUID.randomUUID().toString()
                    .replace("-","").substring(0,6);
        }while(this.redisTemplate.hasKey(PREFIX + key));
        return key;
    }

    public String createParty(String hostName){
        Party party = new Party();
        String key = generatePartyId();
        party.setPartyId(key);
        party.getPlayers().add(hostName);
        party.getPlayerTotalScore().put(hostName,0);
        for(int i=1;i<=4;i++){
            Question question = questionService.findRandomQuestionByDifficulty(i);
            if(question == null) party.getQuestionsList().add("-1");
            else party.getQuestionsList().add(question.getId());
        }
        redisTemplate.opsForValue().set(PREFIX+key,party);
        return key;
    }

    public ResponseEntity<?> joinParty(String partyId,String playerName){
        String key = PREFIX + partyId;
        if(!redisTemplate.hasKey(key)){
            return new ResponseEntity<>("Party not available",
                    HttpStatus.NOT_FOUND);
        }
        Party party = redisTemplate.opsForValue().get(key);
        assert party != null;
        Set<String> players = party.getPlayers();
        if(players.contains(playerName)){
            return new ResponseEntity<>("Player with same name exists in the party",
                    HttpStatus.CONFLICT);
        }
        players.add(playerName);
        HashMap<String,Integer> playerScore = party.getPlayerTotalScore();
        playerScore.put(playerName,0);
        party.setPlayers(players);
        party.setPlayerTotalScore(playerScore);
        redisTemplate.opsForValue().set(key,party);
        return new ResponseEntity<>(players,HttpStatus.ACCEPTED);
    }


    public ResponseEntity<?> submitAnswer(String partyId,String playerName,int round, CodeSubmission code) {
        String key = PREFIX+partyId;
        if(!redisTemplate.hasKey(key)) {
            return new ResponseEntity<>("Party not available",
                    HttpStatus.NOT_FOUND);
        }
        Party party = redisTemplate.opsForValue().get(key);
        assert party != null;
        String fileName = partyId + playerName;
        Question question = questionRepository.findById(party.getQuestionsList().get(round-1)).get();
        List<String> inputs = question.getInput();
        List<String> outputs = question.getOutput();
        int len = inputs.size();
        List<List<String>> actualOutput = new ArrayList<>();
        for(int i=0;i<len;i++){
            List<String> res = codeExecutorService.execute(code,fileName , inputs.get(i),outputs.get(i));
            actualOutput.add(res);
        }
        for(List<String> s : actualOutput){

        }
        return new ResponseEntity<>(actualOutput,HttpStatus.OK);
    }

    public ResponseEntity<?> getPartyById(String partyId) {
        String key = PREFIX+partyId;
        if(!redisTemplate.hasKey(key)) {
            return new ResponseEntity<>("Party not available",
                    HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(redisTemplate.opsForValue().get(key),HttpStatus.OK);
    }
}
