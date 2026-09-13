package com.wxprogrem.controller.common;

import com.wxprogrem.Client.RagFlowClient;
import com.wxprogrem.service.RAGService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AIChatController {
    @Autowired
    private RagFlowClient ragFlowClient;
    @Autowired
    private RAGService ragService;
    @PostMapping
    public String sendMsg(String question) {
        String resp= ragService.response(question);
        return resp;
    }


    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String,String> params){
        try {
            String question = params.get("question");
            String answer = ragFlowClient.chat(question);
            return ResponseEntity.ok(Map.of("code",200,"answer",answer));
        }catch (Exception e){
            return ResponseEntity.ok(Map.of("code",500,"msg",e.getMessage()));
        }
    }
}
