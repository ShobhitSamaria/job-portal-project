package com.example.jobportal.controller;

import com.example.jobportal.model.*;
import com.example.jobportal.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

/**
 * Controller for Job Seeker actions.
 * Delegates business logic to SeekerService and JobService.
 */
@Controller
@RequestMapping("/seeker")
public class SeekerController {

    @Autowired
    private SeekerService seekerService;

    @Autowired
    private JobService jobService; // Reusing the JobService created earlier

    @Autowired
    private RecommendationService recommendationService;

    /**
     * Shows the Seeker Dashboard.
     */
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !"jobseeker".equals(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("profile", seekerService.getOrCreateProfile(user));
        return "seeker/dashboard";
    }

    /**
     * Displays the Profile Edit page.
     */
    @GetMapping("/edit-profile")
    public String showEditProfilePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("profile", seekerService.getOrCreateProfile(user));
        model.addAttribute("user", user);
        return "seeker/edit-profile";
    }

    /**
     * Handles profile update requests.
     */
    @PostMapping("/update-profile")
    public String updateProfile(@ModelAttribute SeekerProfile updatedProfile,
                                @RequestParam String skills,
                                HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        seekerService.updateProfile(user, updatedProfile, skills);
        return "redirect:/seeker/dashboard";
    }

    /**
     * Allows seekers to browse available jobs with filters.
     */
    @GetMapping("/browse-jobs")
    public String browseJobs(@RequestParam(required = false) String sort,
                             @RequestParam(required = false) String experience,
                             HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        // Logic handled via JobService or Repository filters
        // For simplicity, using a basic sort logic here
        List<JobPost> jobs = jobService.getAllJobs(); // Make sure JobService has this method

        if ("oldest".equals(sort)) {
            jobs.sort(Comparator.comparing(JobPost::getPostedDate));
        } else {
            jobs.sort((a, b) -> b.getPostedDate().compareTo(a.getPostedDate()));
        }

        model.addAttribute("jobs", jobs);
        model.addAttribute("appliedJobIds", seekerService.getAppliedJobIds(user));
        model.addAttribute("user", user);
        return "seeker/browse-jobs";
    }

    /**
     * Handles job application submission.
     */
    @PostMapping("/apply-job/{id}")
    public String applyJob(@PathVariable Long id, HttpSession session,
                           @RequestHeader(value = "referer", required = false) String referer) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        // Fetch job through JobService (cleaner)
        JobPost job = jobService.getJobById(id);
        String result = seekerService.applyForJob(user, job);

        // Default redirect location
        String redirectUrl = "/seeker/browse-jobs";

        // Logic to check where the user came from
        if (referer != null) {
            if (referer.contains("/seeker/recommendations")) {
                redirectUrl = "/seeker/recommendations";
            } else if (referer.contains("/seeker/browse-jobs")) {
                redirectUrl = "/seeker/browse-jobs";
            }
        }
        return "redirect:" + redirectUrl + "?status=applied";
    }

    /**
     * Displays all jobs applied by the seeker.
     */
    @GetMapping("/my-applications")
    public String showMyApplications(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("applications", seekerService.getSeekerApplications(user));
        model.addAttribute("user", user);
        return "seeker/my-applications";
    }

    /**
     * Generates AI-based job recommendations based on skills.
     */
    @GetMapping("/recommendations")
    public String getRecommendations(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";

        SeekerProfile profile = seekerService.getOrCreateProfile(user);
        List<JobPost> allJobs = jobService.getAllJobs();

        List<JobRecommendation> recommendations = new ArrayList<>();
        if (profile.getSkills() != null) {
            for (JobPost job : allJobs) {
                int score = recommendationService.calculateMatch(profile.getSkills(), job.getRequiredSkills());
                if (score > 10) {
                    recommendations.add(new JobRecommendation(job, score));
                }
            }
        }
        recommendations.sort((a, b) -> Integer.compare(b.getMatchPercentage(), a.getMatchPercentage()));

        model.addAttribute("recommendations", recommendations);
        model.addAttribute("appliedJobIds", seekerService.getAppliedJobIds(user));
        model.addAttribute("user", user);
        return "seeker/recommendations";
    }
}