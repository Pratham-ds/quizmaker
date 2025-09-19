package com.example.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.question_generator.model.QuestionResponse;

import service.OpenAIService;


@Controller
public class QuestionController {


private final OpenAIService openAIService;


@Autowired
public QuestionController(OpenAIService openAIService) {
this.openAIService = openAIService;
}


@GetMapping("/")
public String index() {
return "index";
}


@PostMapping("/generate")
public String generate(
@RequestParam String topic,
@RequestParam String difficulty,
@RequestParam(defaultValue = "5") int count,
Model model
) {
try {
QuestionResponse qr = openAIService.generateQuestions(topic, difficulty, count);
model.addAttribute("response", qr);
} catch (Exception e) {
model.addAttribute("error", e.getMessage());
}
return "results";
}
}