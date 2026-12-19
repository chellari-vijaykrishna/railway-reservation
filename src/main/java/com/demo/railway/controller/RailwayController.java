package com.demo.railway.controller;

import com.demo.railway.model.*;
import com.demo.railway.service.RailwayStore;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.*;

@Controller
public class RailwayController {
    private final RailwayStore store;
    public RailwayController(RailwayStore store) { this.store=store; }

    @GetMapping("/") public String home(Model model, HttpSession session) {
        model.addAttribute("loggedIn", session.getAttribute("user") != null);
        model.addAttribute("username", session.getAttribute("user"));
        model.addAttribute("trains", store.trains);
        return "index";
    }

    @GetMapping("/register") public String registerPage() { return "register"; }
    @PostMapping("/register") public String register(@RequestParam String username, @RequestParam String password,
            RedirectAttributes ra) {
        if (username.isBlank() || password.length()<6) {
            ra.addFlashAttribute("error","Enter a username and a password of at least 6 characters.");
            return "redirect:/register";
        }
        if (store.users.putIfAbsent(username.trim(), password) != null) {
            ra.addFlashAttribute("error","Username already exists.");
            return "redirect:/register";
        }
        ra.addFlashAttribute("message","Account created. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/login") public String loginPage() { return "login"; }
    @PostMapping("/login") public String login(@RequestParam String username, @RequestParam String password,
            HttpSession session, RedirectAttributes ra) {
        if (password.equals(store.users.get(username))) {
            session.setAttribute("user", username);
            return "redirect:/";
        }
        ra.addFlashAttribute("error","Invalid username or password.");
        return "redirect:/login";
    }
    @GetMapping("/logout") public String logout(HttpSession session) { session.invalidate(); return "redirect:/"; }

    @GetMapping("/search") public String search(@RequestParam String from, @RequestParam String to,
            @RequestParam String date, Model model) {
        List<Train> found = store.trains.stream()
            .filter(t -> t.from.equalsIgnoreCase(from.trim()) && t.to.equalsIgnoreCase(to.trim())).toList();
        model.addAttribute("trains", found); model.addAttribute("from",from);
        model.addAttribute("to",to); model.addAttribute("date",date);
        return "search";
    }

    @GetMapping("/book/{id}") public String bookPage(@PathVariable long id, @RequestParam String date,
            Model model, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("user")==null) return "redirect:/login";
        Train train=store.trains.stream().filter(t->t.id==id).findFirst().orElse(null);
        if (train==null) { ra.addFlashAttribute("error","Train not found."); return "redirect:/"; }
        model.addAttribute("train",train); model.addAttribute("date",date);
        model.addAttribute("passengerCount",1);
        return "book";
    }

    @PostMapping("/pay") public String pay(@RequestParam long trainId, @RequestParam String date,
            @RequestParam String travelClass, @RequestParam String paymentMethod,
            @RequestParam String passengerName, @RequestParam int age, @RequestParam String gender,
            @RequestParam String berth, HttpSession session, RedirectAttributes ra) {
        String user=(String)session.getAttribute("user");
        if (user==null) return "redirect:/login";
        Train train=store.trains.stream().filter(t->t.id==trainId).findFirst().orElse(null);
        if (train==null || train.seats<1) { ra.addFlashAttribute("error","No seats available."); return "redirect:/"; }
        if (passengerName.isBlank() || age<1 || age>120) {
            ra.addFlashAttribute("error","Please enter valid passenger details."); return "redirect:/book/"+trainId+"?date="+date;
        }
        // Demo-only payment simulation. No real payment provider is contacted.
        String pnr="PNR"+store.bookingSequence.getAndIncrement();
        Booking b=new Booking(); b.pnr=pnr; b.username=user; b.trainName=train.name; b.trainNumber=train.number;
        b.from=train.from; b.to=train.to; b.journeyDate=LocalDate.parse(date); b.travelClass=travelClass;
        b.paymentMethod=paymentMethod; b.status="CONFIRMED";
        b.amount=train.fare * (travelClass.equals("3A")?2.2:travelClass.equals("2A")?3.1:travelClass.equals("1A")?4.2:1);
        b.passengers=List.of(new Passenger(passengerName,age,gender,berth));
        train.seats--; store.bookings.put(pnr,b);
        return "redirect:/ticket/"+pnr;
    }

    @GetMapping("/ticket/{pnr}") public String ticket(@PathVariable String pnr, Model model, HttpSession session) {
        Booking b=store.bookings.get(pnr);
        if (b==null || !Objects.equals(session.getAttribute("user"), b.username)) return "redirect:/";
        model.addAttribute("booking",b); return "ticket";
    }

    @GetMapping("/history") public String history(Model model, HttpSession session) {
        String user=(String)session.getAttribute("user"); if(user==null) return "redirect:/login";
        model.addAttribute("bookings",store.bookings.values().stream().filter(b->b.username.equals(user))
                .sorted(Comparator.comparing((Booking b)->b.journeyDate).reversed()).toList());
        return "history";
    }

    @PostMapping("/cancel/{pnr}") public String cancel(@PathVariable String pnr, HttpSession session, RedirectAttributes ra) {
        Booking b=store.bookings.get(pnr);
        if(b!=null && Objects.equals(session.getAttribute("user"),b.username) && b.status.equals("CONFIRMED")) {
            b.status="CANCELLED"; ra.addFlashAttribute("message","Ticket "+pnr+" cancelled. Demo refund recorded.");
        } else ra.addFlashAttribute("error","Ticket could not be cancelled.");
        return "redirect:/history";
    }

    @GetMapping("/pnr") public String pnrPage() { return "pnr"; }
    @PostMapping("/pnr") public String pnr(@RequestParam String pnr, Model model) {
        model.addAttribute("booking",store.bookings.get(pnr)); model.addAttribute("searched",true); return "pnr";
    }
}
