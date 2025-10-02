package com.example.codebrawl.service;

import com.example.codebrawl.model.Question;
import com.example.codebrawl.repositories.QuestionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question findRandomQuestionByDifficulty(int round){
        String diff = "";
        if(round == 1 || round == 2) diff = "EASY";
        else if(round == 3) diff = "MEDIUM";
        else diff = "HARD";
        Optional<List<Question>> list = questionRepository.findByDifficulty(diff);
        if(list.isEmpty()){
            return null;
        }
        else{
            List<Question> questionList = list.get();
            if(questionList.isEmpty()) return null;
            int ind = (int) Math.floor(questionList.size() * Math.random());
            return questionList.get(ind);
        }
    }

    public Optional<Question> addQuestion(Question question) {
        Question savedQuestion = questionRepository.save(question);
        return Optional.of(savedQuestion);
    }

    public ResponseEntity<?> getQuestionById(String questionId) {
        Optional<Question> question = questionRepository.findById(questionId);
        if(question.isEmpty()){
            return new ResponseEntity<>("No Questions with that id", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(question.get(),HttpStatus.OK);
    }
}
