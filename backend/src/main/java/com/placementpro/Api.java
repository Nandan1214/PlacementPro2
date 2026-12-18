package com.placementpro;
import java.util.*;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
// @RestController @RequestMapping("/api")
public class Api {
 final JdbcTemplate db; final PasswordEncoder enc;
 Api(JdbcTemplate db,PasswordEncoder enc){this.db=db;this.enc=enc;}
 record Registration(String username,String password){} record Profile(String branch,double cgpa,int backlogs){} record Company(String name,String job,double cgpa,String branch,int backlogs,String deadline,String packageText){} record Status(String status){} record Submission(String topic,List<Integer> answers){}
 void check(boolean ok){if(!ok)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid input");}
 @GetMapping("/csrf") Map<String,String> csrf(CsrfToken t){return Map.of("token",t.getToken(),"header",t.getHeaderName());}
 @PostMapping("/register") void register(@RequestBody Registration r){check(r.username()!=null&&r.username().matches("[a-zA-Z0-9_]{3,40}")&&!r.username().equalsIgnoreCase("admin")&&r.password()!=null&&r.password().length()>=8&&r.password().length()<=64);try{db.update("INSERT INTO accounts VALUES (?,?,?)",r.username(),enc.encode(r.password()),"STUDENT");}catch(org.springframework.dao.DuplicateKeyException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Username exists");}}
 @GetMapping("/me") Map<String,Object> me(Principal p){return db.queryForMap("SELECT username,role FROM accounts WHERE username=?",p.getName());}
 @GetMapping("/profile") Map<String,Object> profile(Principal p){return db.queryForList("SELECT branch,cgpa,backlogs FROM profiles WHERE username=?",p.getName()).stream().findFirst().orElse(Map.of("branch","CSE","cgpa",0,"backlogs",0));}
 @PutMapping("/profile") @org.springframework.transaction.annotation.Transactional void profile(Principal p,@RequestBody Profile r){check(List.of("CSE","ECE","EEE","MECH","CIVIL","IT","Other").contains(r.branch())&&r.cgpa()>=0&&r.cgpa()<=10&&r.backlogs()>=0&&r.backlogs()<=50);db.update("DELETE FROM profiles WHERE username=?",p.getName());db.update("INSERT INTO profiles VALUES (?,?,?,?)",p.getName(),r.branch(),r.cgpa(),r.backlogs());}
 @GetMapping("/companies") List<Map<String,Object>> companies(){return db.queryForList("SELECT * FROM companies ORDER BY id");}
 @PostMapping("/admin/companies") void add(@RequestBody Company c){check(c.name()!=null&&!c.name().isBlank()&&c.job()!=null&&!c.job().isBlank()&&c.cgpa()>=0&&c.cgpa()<=10&&c.backlogs()>=0);try{java.time.LocalDate.parse(c.deadline());}catch(Exception e){check(false);}db.update("INSERT INTO companies(name,job,cgpa,branch,backlogs,deadline,package_text) VALUES (?,?,?,?,?,?,?)",c.name(),c.job(),c.cgpa(),c.branch(),c.backlogs(),c.deadline(),c.packageText());}
 @GetMapping("/applications") List<Map<String,Object>> apps(Principal p){return db.queryForList("SELECT a.company_id,a.status,c.name,c.job FROM applications a JOIN companies c ON c.id=a.company_id WHERE a.username=?",p.getName());}
 @PostMapping("/applications/{id}") void apply(Principal p,@PathVariable long id){var rows=db.queryForList("SELECT c.id FROM companies c JOIN profiles p ON p.username=? WHERE c.id=? AND p.cgpa>=c.cgpa AND p.backlogs<=c.backlogs AND (c.branch='Any' OR c.branch=p.branch) AND c.deadline>=?",p.getName(),id,java.time.LocalDate.now().toString());check(!rows.isEmpty());try{db.update("INSERT INTO applications VALUES (?,?,?)",p.getName(),id,"Applied");}catch(org.springframework.dao.DuplicateKeyException e){throw new ResponseStatusException(HttpStatus.CONFLICT);}}
 @GetMapping("/admin/applications") List<Map<String,Object>> all(){return db.queryForList("SELECT a.*,c.name FROM applications a JOIN companies c ON c.id=a.company_id");}
 @PutMapping("/admin/applications/{user}/{id}") void status(@PathVariable String user,@PathVariable long id,@RequestBody Status s){check(List.of("Applied","Shortlisted","Selected","Rejected").contains(s.status()));db.update("UPDATE applications SET status=? WHERE username=? AND company_id=?",s.status(),user,id);}
 record Question(String prompt,List<String> options,int answer,String explanation){}
 static Question q(String p,int a,String e,String...o){return new Question(p,List.of(o),a,e);}
 static final Map<String,List<Question>> BANK=Map.of("Aptitude",List.of(q("20% of 250?",1,"250 × 0.2 = 50","25","50","75","100"),q("Average of 4, 8, 12?",2,"24 / 3 = 8","4","6","8","12"),q("A train covers 120 km in 2 hours. Speed?",0,"Distance / time = 60","60 km/h","40 km/h","80 km/h","120 km/h")),"Java",List.of(q("Which keyword creates a subclass?",1,"extends establishes class inheritance","implements","extends","import","static"),q("Array indexing starts at?",0,"Java arrays are zero-indexed","0","1","-1","2"),q("Which type stores true or false?",2,"boolean stores logical values","int","char","boolean","String")),"SQL",List.of(q("Which clause filters rows?",0,"WHERE filters rows before grouping","WHERE","ORDER BY","SELECT","JOIN"),q("Which function counts rows?",1,"COUNT(*) counts rows","SUM","COUNT","AVG","MAX"),q("Which constraint uniquely identifies a row?",2,"A primary key identifies each row","DEFAULT","CHECK","PRIMARY KEY","NULL")));
 @GetMapping("/quiz/{topic}") List<Map<String,Object>> quiz(@PathVariable String topic){check(BANK.containsKey(topic));return BANK.get(topic).stream().map(q->Map.<String,Object>of("prompt",q.prompt(),"options",q.options())).toList();}
 @PostMapping("/quiz") Map<String,Object> submit(Principal p,@RequestBody Submission s){check(BANK.containsKey(s.topic())&&s.answers()!=null);var qs=BANK.get(s.topic());check(s.answers().size()==qs.size());int score=0;var feedback=new ArrayList<String>();for(int i=0;i<qs.size();i++){var q=qs.get(i);if(Objects.equals(s.answers().get(i),q.answer()))score++;feedback.add(q.explanation());}db.update("INSERT INTO attempts(username,topic,score,total) VALUES (?,?,?,?)",p.getName(),s.topic(),score,qs.size());return Map.of("score",score,"total",qs.size(),"feedback",feedback);}
 @GetMapping("/attempts") List<Map<String,Object>> attempts(Principal p){return db.queryForList("SELECT topic,score,total FROM attempts WHERE username=? ORDER BY id DESC",p.getName());}
}
