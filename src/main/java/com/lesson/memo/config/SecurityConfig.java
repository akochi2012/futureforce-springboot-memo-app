package com.lesson.memo.config;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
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
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/admin/signin", "/admin/signup", "/css/**", "/h2-console/**").permitAll()
						.anyRequest().authenticated())

				.formLogin(form -> form
						.loginPage("/admin/signin") // ①ログイン画面URL
						.loginProcessingUrl("/admin/login") // ②ログイン処理URL
						.defaultSuccessUrl("/memo", true) // ③成功後の遷移先
						.permitAll())
						
				.logout(logout -> logout
						.logoutUrl("/admin/logout")
						.logoutSuccessUrl("/admin/signin")
						.permitAll());

		// 2. H2コンソールに対するCSRF保護を無効化
		http.csrf(csrf -> csrf
				.ignoringRequestMatchers(PathRequest.toH2Console())
				.ignoringRequestMatchers("/h2-console/**"));

		// 3. H2コンソールの iframe 表示を許可（同一オリジンのみ）
		http.headers(headers -> headers
				.frameOptions(frame -> frame.sameOrigin()));

		return http.build();
	}

	@Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(adminDetailService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }
    
}
