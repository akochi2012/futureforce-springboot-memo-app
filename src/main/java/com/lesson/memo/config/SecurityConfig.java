package com.lesson.memo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.lesson.memo.security.AdminDetailService;

@Configuration
public class SecurityConfig {
	
	 private final AdminDetailService adminDetailService;
	 
	   public SecurityConfig(AdminDetailService adminDetailService) {
	        this.adminDetailService = adminDetailService;
	    }
	   
	    @Bean
	    public PasswordEncoder passwordEncoder() {
	        return new BCryptPasswordEncoder();
	    }
	    
		@Bean
	    public DaoAuthenticationProvider authenticationProvider() {
	        DaoAuthenticationProvider provider =
	                new DaoAuthenticationProvider();

	        provider.setUserDetailsService(adminDetailService);
	        provider.setPasswordEncoder(passwordEncoder());

	        return provider;
	    }

    @Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/admin/signin", "/admin/signup", "/css/**", "/h2-console/**").permitAll()
						.anyRequest().authenticated())

				.formLogin(form -> form
						.loginPage("/admin/signin") 
						.loginProcessingUrl("/admin/login") 
						.defaultSuccessUrl("/memo", true) 
						.permitAll())
						
				.logout(logout -> logout
						.logoutUrl("/admin/logout")
						.logoutSuccessUrl("/admin/signin")
						.permitAll());

		return http.build();
	}
}
