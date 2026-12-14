package com.placementpro;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder encoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService users(JdbcTemplate db){return name -> db.query("SELECT * FROM accounts WHERE username=?",(r,i)->User.withUsername(r.getString("username")).password(r.getString("password")).roles(r.getString("role")).build(),name).stream().findFirst().orElseThrow(()->new UsernameNotFoundException("Unknown user"));}
 @Bean SecurityFilterChain security(HttpSecurity h) throws Exception {return h.csrf(c->c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())).authorizeHttpRequests(a->a.requestMatchers("/","/index.html","/style.css","/app.js","/api/csrf","/api/register","/error").permitAll().requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().authenticated()).formLogin(f->f.loginPage("/").loginProcessingUrl("/login").successHandler((q,r,a)->r.setStatus(200)).failureHandler((q,r,e)->r.setStatus(401))).logout(l->l.logoutSuccessHandler((q,r,a)->r.setStatus(200))).exceptionHandling(e->e.authenticationEntryPoint((q,r,x)->r.setStatus(401))).build();}
 @Bean CommandLineRunner seed(JdbcTemplate db,PasswordEncoder enc,@Value("${ADMIN_PASSWORD:}") String pass){return args->{if(!pass.isBlank() && pass.length()>=12 && db.queryForObject("SELECT COUNT(*) FROM accounts WHERE username='admin'",Integer.class)==0)db.update("INSERT INTO accounts VALUES (?,?,?)","admin",enc.encode(pass),"ADMIN"); if(db.queryForObject("SELECT COUNT(*) FROM companies",Integer.class)==0){for(String[] c:new String[][]{{"Demo TCS","Software Engineer","6.0","Any","0","3.5 LPA"},{"Demo Infosys","Systems Engineer","6.5","Any","0","4 LPA"},{"Demo Tech Labs","Java Developer","7.0","CSE","1","6 LPA"}})db.update("INSERT INTO companies(name,job,cgpa,branch,backlogs,deadline,package_text) VALUES (?,?,?,?,?,?,?)",c[0],c[1],Double.parseDouble(c[2]),c[3],Integer.parseInt(c[4]),"2099-12-31",c[5]);}};}
}
