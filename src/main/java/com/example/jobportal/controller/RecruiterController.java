package com.example.jobportal.controller;

import com.example.jobportal.model.*;
import com.example.jobportal.service.JobService;
import com.example.jobportal.service.RecruiterService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

/**
 * Controller for Recruiter (Employer) actions.
 * Follows the MVC pattern by delegating business logic to Service layers.
 */
@Controller
@RequestMapping("/recruiter")
public class RecruiterController {

    @Autowired
    private RecruiterService recruiterService;

    @Autowired
    private JobService jobService;

    /**
     * Display Recruiter Dashboard with Profile summary.
     */
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        // Role-based Security check
        if (user == null || !"employer".equals(user.getRole())) {
            return "redirect:/login";
        }

        RecruiterProfile profile = recruiterService.getOrCreateProfile(user);
        model.addAttribute("profile", profile);
        model.addAttribute("user", user);
        return "recruiter/dashboard";
    }

    /**
     * Show page to post a new job.
     */
    @GetMapping("/post-job")
    public String showPostJobPage() {
        return "recruiter/post-job";
    }

    /**
     * Save a new job post.
     */
    @PostMapping("/save-job")
    public String saveJob(@ModelAttribute JobPost job, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        ra.addFlashAttribute("successMsg", "Job posted successfully!"); // Message set

        recruiterService.postNewJob(user, job);
        return "redirect:/recruiter/dashboard?status=posted";
    }

    /**
     * Display list of jobs posted by the current recruiter.
     */
    @GetMapping("/my-jobs")
    public String showMyJobs(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("jobs", jobService.getJobsByRecruiter(user));
        model.addAttribute("user", user);
        return "recruiter/my-jobs";
    }

    /**
     * Delete a job post.
     */
    @GetMapping("/delete-job/{id}")
    public String deleteJob(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        jobService.deleteJobById(id, user.getId());
        return "redirect:/recruiter/my-jobs?status=deleted";
    }

    /**
     * Page to view candidates for all posted jobs.
     */
    @GetMapping("/matched-candidates")
    public String viewMatchedCandidates(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        List<JobPost> recruiterJobs = jobService.getJobsByRecruiter(user);

        model.addAttribute("jobs", recruiterJobs != null ? recruiterJobs : new ArrayList<>());        model.addAttribute("user", user);
        return "recruiter/matched-candidates";
    }

    /**
     * API Endpoint for AJAX: Fetch candidates for a specific job.
     */
    @GetMapping("/api/candidates/{jobId}")
    @ResponseBody
    public List<Map<String, Object>> getCandidatesForJob(@PathVariable Long jobId) {
        return jobService.getApplicantsWithMatchScore(jobId);
    }

    // Profile Edit/Update routes remain here using recruiterService...
    @GetMapping("/edit-profile")
    public String showEditProfilePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("profile", recruiterService.getOrCreateProfile(user));
        return "recruiter/edit-profile";
    }

    @PostMapping("/update-profile")
    public String updateProfile(@ModelAttribute RecruiterProfile updatedProfile, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        recruiterService.updateProfile(user, updatedProfile);
        return "redirect:/recruiter/dashboard";
    }
}