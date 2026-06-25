package com.pizza.onlinepizza.controller;

import com.pizza.onlinepizza.dto.LoginRequest;
import com.pizza.onlinepizza.entity.Customer;
import com.pizza.onlinepizza.exception.DuplicateEmailException;
import com.pizza.onlinepizza.exception.DuplicateUsernameException;
import com.pizza.onlinepizza.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Spring MVC Controller for Customer Registration (US-001) and Login (US-002).
 *
 * <p>URL Mappings:
 * <ul>
 *   <li>{@code GET  /customer/register} – Display the registration form</li>
 *   <li>{@code POST /customer/register} – Process and validate the form submission</li>
 *   <li>{@code GET  /customer/login}    – Display the login form</li>
 *   <li>{@code POST /customer/login}    – Process authentication</li>
 *   <li>{@code GET  /customer/dashboard}– Display successful login page</li>
 *   <li>{@code GET  /customer/logout}   – Process logout and invalidate session</li>
 * </ul>
 *
 * <p>Follows the <strong>Post-Redirect-Get (PRG)</strong> pattern.
 *
 * US-001 : Customer Registration
 * US-002 : Customer Login
 */
@Controller
@RequestMapping("/customer")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    /** Thymeleaf template paths */
    private static final String VIEW_REGISTER = "customer/register";
    private static final String VIEW_LOGIN = "customer/login";
    private static final String VIEW_LOGIN_SUCCESS = "customer/login-success";
    private static final String VIEW_LOGIN_ERROR = "customer/login-error"; // Generic error page if needed

    /** Redirect targets */
    private static final String REDIRECT_REGISTER = "redirect:/customer/register";
    private static final String REDIRECT_LOGIN = "redirect:/customer/login";
    private static final String REDIRECT_DASHBOARD = "redirect:/customer/dashboard";
    private static final String REDIRECT_HOME = "redirect:/";

    private final CustomerService customerService;

    /**
     * Constructor-based dependency injection.
     *
     * @param customerService the customer business service
     */
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // =========================================================================
    // US-001 : GET  /customer/register  –  Show Registration Form
    // =========================================================================

    /**
     * Handles GET requests to display an empty registration form.
     *
     * @param model Spring MVC model for passing data to the Thymeleaf view
     * @return the registration Thymeleaf template name
     */
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        logger.debug("Rendering customer registration form");
        if (!model.containsAttribute("customer")) {
            model.addAttribute("customer", new Customer());
        }
        return VIEW_REGISTER;
    }

    // =========================================================================
    // US-001 : POST /customer/register  –  Process Registration Form
    // =========================================================================

    /**
     * Handles POST requests to process the customer registration form.
     */
    @PostMapping("/register")
    public String processRegistration(
            @Valid @ModelAttribute("customer") Customer customer,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        logger.info("Processing registration for username: '{}'", customer.getUsername());

        if (bindingResult.hasErrors()) {
            logger.debug("Registration form has {} validation error(s)", bindingResult.getErrorCount());
            return VIEW_REGISTER;
        }

        try {
            customerService.registerCustomer(customer);
            redirectAttributes.addFlashAttribute("successMessage",
                "🎉 Registration successful! Welcome, " + customer.getCustomerName() +
                "! You can now log in to your account.");
            logger.info("Customer '{}' registered successfully.", customer.getUsername());
            return REDIRECT_LOGIN;

        } catch (DuplicateUsernameException ex) {
            bindingResult.rejectValue("username", "error.customer", ex.getMessage());
            logger.warn("Duplicate username rejected: '{}'", customer.getUsername());
            return VIEW_REGISTER;

        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "error.customer", ex.getMessage());
            logger.warn("Duplicate email rejected: '{}'", customer.getEmail());
            return VIEW_REGISTER;

        } catch (Exception ex) {
            logger.error("Unexpected error during customer registration: ", ex);
            model.addAttribute("errorMessage",
                "An unexpected error occurred. Please try again later.");
            return VIEW_REGISTER;
        }
    }

    // =========================================================================
    // US-002 : GET /customer/login – Show Login Form
    // =========================================================================

    /**
     * Handles GET requests to display the login form.
     */
    @GetMapping("/login")
    public String showLoginForm(Model model, HttpSession session) {
        // If already logged in, redirect to dashboard
        if (session.getAttribute("loggedInUser") != null) {
            return REDIRECT_DASHBOARD;
        }
        
        logger.debug("Rendering customer login form");
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return VIEW_LOGIN;
    }

    // =========================================================================
    // US-002 : POST /customer/login – Process Login Authentication
    // =========================================================================

    /**
     * Handles POST requests to authenticate the customer.
     */
    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("loginRequest") LoginRequest loginRequest,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Model model) {

        logger.info("Processing login attempt for username: '{}'", loginRequest.getUsername());

        // Basic format validation
        if (bindingResult.hasErrors()) {
            return VIEW_LOGIN;
        }

        try {
            // Authenticate via service
            Optional<Customer> authenticatedCustomer = customerService.authenticate(
                    loginRequest.getUsername(), loginRequest.getPassword());

            if (authenticatedCustomer.isPresent()) {
                Customer customer = authenticatedCustomer.get();
                
                // Session Management
                session.setAttribute("loggedInUser", customer.getUsername());
                session.setAttribute("customerName", customer.getCustomerName());
                session.setAttribute("customerId", customer.getCustomerId());
                
                logger.info("Customer '{}' logged in successfully.", customer.getUsername());
                return REDIRECT_DASHBOARD;
            } else {
                // Generic error to avoid username enumeration
                redirectAttributes.addFlashAttribute("errorMessage", "Invalid username or password.");
                return REDIRECT_LOGIN;
            }
        } catch (Exception ex) {
            logger.error("Unexpected error during customer login: ", ex);
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            return REDIRECT_LOGIN;
        }
    }

    // =========================================================================
    // US-002 : GET /customer/dashboard – Show Success Page
    // =========================================================================

    /**
     * Displays a successful login dashboard. Secures the page by checking session.
     */
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        String loggedInUser = (String) session.getAttribute("loggedInUser");
        
        if (loggedInUser == null) {
            // Not authenticated
            return REDIRECT_LOGIN;
        }
        
        // Optionally load full customer data from DB if needed
        Optional<Customer> customerOpt = customerService.findByUsername(loggedInUser);
        if (customerOpt.isEmpty()) {
            // Edge case: user deleted from DB while session active
            session.invalidate();
            return REDIRECT_LOGIN;
        }
        
        model.addAttribute("customer", customerOpt.get());
        return VIEW_LOGIN_SUCCESS;
    }

    // =========================================================================
    // US-002 : GET /customer/logout – Process Logout
    // =========================================================================

    /**
     * Invalidates the session and redirects to home or login page.
     */
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        if (session != null) {
            session.invalidate();
            logger.info("Session invalidated during logout.");
        }
        redirectAttributes.addFlashAttribute("successMessage", "You have been successfully logged out.");
        return REDIRECT_LOGIN;
    }
}
