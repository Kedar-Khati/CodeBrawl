package com.example.codebrawl.model;

import com.example.codebrawl.enums.Difficulty;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document
public class Question{
    @Id
    private String id;

    private String questionTitle;
    private String description;
    private Difficulty difficulty;
    private List<String> input;
    private List<String> output;
}
