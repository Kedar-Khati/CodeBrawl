package com.example.codebrawl.model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.io.Serializable;
import java.util.*;

@Data
public class Party implements Serializable {
    private String partyId;
    @JsonDeserialize(as= HashSet.class)
    private Set<String> players;
    private HashMap<String,Integer> playerTotalScore;
    private List<String> questionsList;
    public Party() {
        this.partyId = "";
        this.players = new HashSet<>();
        this.playerTotalScore = new HashMap<>();
        this.questionsList = new ArrayList<>();
    }
}
