package com.example.codebrawl.controller;

import com.example.codebrawl.model.Question;
import com.example.codebrawl.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService questionService;

    @Autowired
    public QuestionController(QuestionService questionService){
        this.questionService = questionService;
    }

    @PostMapping("/")
    public ResponseEntity<?> addQuestion(@RequestBody Question question){
        Optional<Question> saved = questionService.addQuestion(question);
        if(saved.isEmpty()){
            return new ResponseEntity<>("Could not save the question",
                    HttpStatus.NOT_ACCEPTABLE);
        }
        return new ResponseEntity<>(question,HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<?> getQuestionByRound(@RequestParam int round){
        Question question = questionService.findRandomQuestionByDifficulty(round);
        if(question == null){
            return new ResponseEntity<>("No Questions present",
                    HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(question,HttpStatus.OK);
    }

    @GetMapping("/{questionId}")
    public ResponseEntity<?> getQuestionById(@PathVariable String questionId){
        return questionService.getQuestionById(questionId);
    }
}
