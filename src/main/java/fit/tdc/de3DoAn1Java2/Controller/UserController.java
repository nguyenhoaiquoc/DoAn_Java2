package fit.tdc.de3DoAn1Java2.Controller;

import fit.tdc.de3DoAn1Java2.Model.QrToken;
import fit.tdc.de3DoAn1Java2.Model.User;
import fit.tdc.de3DoAn1Java2.repository.QrTokenRepository;
import fit.tdc.de3DoAn1Java2.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;

@Controller
public class UserController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private QrTokenRepository qrTokenRepository;

	private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@PostConstruct
	public void createDefaultAdmin() {
		String defaultAdminUsername = "admin";
		String defaultAdminPassword = "123";

		if (userRepository.findByUsername(defaultAdminUsername).isEmpty()) {
			User admin = new User();
			admin.setUsername(defaultAdminUsername);
			admin.setPassword(encodePassword(defaultAdminPassword));
			admin.setRole("ADMIN");
			userRepository.save(admin);
			System.out.println("Tài khoản admin đã được tạo tự động.");
		} else {
			System.out.println("Tài khoản admin đã tồn tại.");
		}
	}

	public String encodePassword(String password) {
		return passwordEncoder.encode(password);
	}

	// Hiển thị trang đăng nhập
	@GetMapping("/login")
	public String showLoginPage(Model model) {
		model.addAttribute("user", new User());
		return "login";
	}

	@PostMapping("/login")
	public String login(@ModelAttribute User user, HttpSession session, RedirectAttributes redirectAttributes) {
		Optional<User> foundUser = userRepository.findByUsername(user.getUsername());

		if (foundUser.isPresent() && passwordEncoder.matches(user.getPassword(), foundUser.get().getPassword())) {
			User loggedInUser = foundUser.get();
			session.setAttribute("loggedInUser", loggedInUser);
			session.setAttribute("userId", loggedInUser.getId());
			session.setAttribute("username", loggedInUser.getUsername());
			session.setAttribute("role", loggedInUser.getRole());

			if ("ADMIN".equals(loggedInUser.getRole())) {
				return "redirect:/admin";
			} else {
				return "redirect:/documents";
			}
		} else {
			redirectAttributes.addFlashAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
			return "redirect:/login";
		}
	}

	// Tạo token QR và lưu vào database
	@GetMapping("/generate-qr-token")
	@ResponseBody
	public ResponseEntity<Map<String, String>> generateQrToken(@RequestParam("username") String username) {
		Map<String, String> response = new HashMap<>();

		if (username == null || username.trim().isEmpty()) {
			response.put("error", "Vui lòng nhập tài khoản!");
			return ResponseEntity.badRequest().body(response);
		}

		Optional<User> userOpt = userRepository.findByUsername(username.trim());
		if (!userOpt.isPresent()) {
			response.put("error", "Tài khoản không tồn tại!");
			return ResponseEntity.badRequest().body(response);
		}

		User user = userOpt.get();
		System.out.println("Generating QR token for user: " + user.getUsername() + ", ID: " + user.getId());

		String token = UUID.randomUUID().toString();
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime expiresAt = now.plusMinutes(2);

		QrToken qrToken = new QrToken();
		qrToken.setToken(token);
		qrToken.setUser(user);
		qrToken.setCreatedAt(now);
		qrToken.setExpiresAt(expiresAt);
		qrTokenRepository.save(qrToken);

		System.out.println("Saved QR token: " + token + ", user_id: "
				+ (qrToken.getUser() != null ? qrToken.getUser().getId() : "NULL"));

		response.put("url", "https://9afb-2402-800-6311-456c-293e-ec99-7091-5fcf.ngrok-free.app/login/qr?token=" + token);
		return ResponseEntity.ok(response);
	}

	// Xử lý đăng nhập bằng QR code
	@GetMapping("/login/qr")
	public String loginByQr(@RequestParam("token") String token, HttpSession session,
			RedirectAttributes redirectAttributes) {
		Optional<QrToken> qrTokenOpt = qrTokenRepository.findByToken(token);

		if (!qrTokenOpt.isPresent()) {
			redirectAttributes.addFlashAttribute("error", "Mã QR không hợp lệ!");
			return "redirect:/login";
		}

		QrToken qrToken = qrTokenOpt.get();
		LocalDateTime now = LocalDateTime.now();

		if (now.isAfter(qrToken.getExpiresAt())) {
			System.out.println("Deleting QR token: " + qrToken.getToken());
			qrTokenRepository.delete(qrToken);
			redirectAttributes.addFlashAttribute("error", "Mã QR đã hết hạn!");
			return "redirect:/login";
		}

		User loggedInUser = qrToken.getUser();
		if (loggedInUser == null) {
			qrTokenRepository.delete(qrToken);
			redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng liên kết với mã QR!");
			return "redirect:/login";
		}

		session.setAttribute("loggedInUser", loggedInUser);
		session.setAttribute("userId", loggedInUser.getId());
		session.setAttribute("username", loggedInUser.getUsername());
		session.setAttribute("role", loggedInUser.getRole());

		// Xóa token sau khi sử dụng
		qrTokenRepository.delete(qrToken);

		if ("ADMIN".equals(loggedInUser.getRole())) {
			return "redirect:/admin";
		} else {
			return "redirect:/documents";
		}
	}

	// Hiển thị trang đăng ký
	@GetMapping("/register")
	public String showRegisterPage(Model model) {
		model.addAttribute("user", new User());
		return "register";
	}

	// Xử lý đăng ký
	@PostMapping("/register")
	public String register(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
		try {
			Optional<User> existingUser = userRepository.findByUsername(user.getUsername());
			if (existingUser.isPresent()) {
				redirectAttributes.addFlashAttribute("error", "Tên đăng nhập đã tồn tại!");
				return "redirect:/register";
			}

			if (user.getRole() == null || user.getRole().isEmpty()) {
				user.setRole("USER");
			}

			user.setPassword(encodePassword(user.getPassword()));
			userRepository.save(user);
			redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
			return "redirect:/login";
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi đăng ký!");
			return "redirect:/register";
		}
	}

	// Đăng xuất
	@GetMapping("/logout")
	public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
		session.invalidate();
		redirectAttributes.addFlashAttribute("message", "Đăng xuất thành công!");
		return "redirect:/login";
	}

	// Trang chủ - redirect đến login nếu chưa đăng nhập
	@GetMapping({ "/", "/home" })
	public String home(HttpSession session) {
		User loggedInUser = (User) session.getAttribute("loggedInUser");
		if (loggedInUser == null) {
			return "redirect:/login";
		}

		if ("ADMIN".equals(loggedInUser.getRole())) {
			return "redirect:/admin";
		} else {
			return "redirect:/documents";
		}
	}

	private boolean isLoggedIn(HttpSession session) {
		return session.getAttribute("loggedInUser") != null;
	}

	private boolean isAdmin(HttpSession session) {
		String role = (String) session.getAttribute("role");
		return "ADMIN".equals(role);
	}
	
	@Transactional
	@Scheduled(fixedRate = 600000) // Chạy mỗi 10 phút
	public void cleanupExpiredTokens() {
	    qrTokenRepository.deleteByExpiresAtBefore(LocalDateTime.now());
	    System.out.println("Cleaned up expired QR tokens at " + LocalDateTime.now());
	}
}