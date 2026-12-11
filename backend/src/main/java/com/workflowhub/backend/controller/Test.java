package com.workflowhub.backend.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;



@RestController
@CrossOrigin(origins="http://localhost:3000")
public class Test {
    public String name;
    public int age;
    @GetMapping("/api/test-api")
    
    
    public Test[] Testapi() {
        Test test = new Test();
test.name = "John Doe";
test.age = 30;
Test test1 = new Test();
test1.name = "Jane Smith";
test1.age = 25;
        //String message = "hello from backend";
        
        return new Test[]{test, test1};
    }
    
}
