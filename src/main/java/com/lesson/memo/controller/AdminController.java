package com.lesson.memo.controller;

import java.time.LocalDateTime;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.lesson.memo.model.Admin;
import com.lesson.memo.repository.AdminRepository;


@Controller
@RequestMapping("/admin")
public class AdminController {
	
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
	//	ログイン画面表示
	@GetMapping("/signin")
	public String showLogin(){
		return "admin-signin";
	}
	
    //ユーザー登録画面表示
	@GetMapping("/signup")
	public String showRegist(Model model) {
		model.addAttribute("admin", new Admin());
		return "admin-signup";
	}

	//	ユーザー登録処理
	@PostMapping("/signup")
	public String create(@ModelAttribute @Valid Admin admin,
			BindingResult result) {
	    // メールアドレス重複チェック
	    if (adminRepository.existsByEmail(admin.getEmail())) {
	        result.rejectValue(
	            "email",
	            "",
	            "このメールアドレスは既に登録されています"
	        );
	    }
		
		if (result.hasErrors()) {
			return "admin-signup";
		}
		
		admin.setCreatedAt(LocalDateTime.now());
		admin.setUpdatedAt(LocalDateTime.now());
		admin.setPassword(passwordEncoder.encode(admin.getPassword()));
		adminRepository.save(admin);
		System.out.println("保存完了");
		return "redirect:/admin/signin";
	}
}