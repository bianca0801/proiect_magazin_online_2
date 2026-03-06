package com.magazin.manager.controller;

import com.magazin.manager.entity.Client;
import com.magazin.manager.entity.Comanda;
import com.magazin.manager.entity.Produs;
import com.magazin.manager.repository.ClientRepository;
import com.magazin.manager.repository.ComandaRepository;
import com.magazin.manager.repository.ProdusRepository;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
public class MainController {

    @Autowired private ClientRepository clientRepo;
    @Autowired private ProdusRepository produsRepo;
    @Autowired private ComandaRepository comandaRepo;

    @GetMapping("/")
    public String home() { return "index"; }

    @GetMapping("/selection")
    public String selection() { return "selection"; }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String checkLogin(@RequestParam String username, @RequestParam String password, HttpSession session) {
        if ("admin".equals(username) && "admin".equals(password)) {
            session.setAttribute("user", "admin");
            return "redirect:/admin";
        }
        return "redirect:/login?error";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/admin")
    public String admin(Model model,
                        @RequestParam(required = false) Long editProdusId,
                        @RequestParam(required = false) Long editClientId,
                        HttpSession session) {
        if (session.getAttribute("user") == null) return "redirect:/login";

        model.addAttribute("listaClienti", clientRepo.findAll());
        model.addAttribute("listaProduse", produsRepo.findAll());
        model.addAttribute("listaComenzi", comandaRepo.findAll());
        model.addAttribute("editProdusId", editProdusId);
        model.addAttribute("editClientId", editClientId);
        return "admin";
    }

    @PostMapping("/admin/update/produs")
    public String updateProdusInline(@ModelAttribute Produs produs) { produsRepo.save(produs); return "redirect:/admin"; }

    @PostMapping("/admin/update/client")
    public String updateClientInline(@ModelAttribute Client client) { clientRepo.save(client); return "redirect:/admin"; }

    @GetMapping("/admin/delete/produs/{id}")
    public String deleteProdus(@PathVariable Long id) {
        List<Comanda> comenzi = comandaRepo.findAll();
        for (Comanda c : comenzi) { if (c.getProdus() != null && c.getProdus().getId().equals(id)) comandaRepo.delete(c); }
        produsRepo.deleteById(id); return "redirect:/admin";
    }

    @GetMapping("/admin/delete/client/{id}")
    public String deleteClient(@PathVariable Long id) {
        List<Comanda> comenzi = comandaRepo.findAll();
        for (Comanda c : comenzi) { if (c.getClient() != null && c.getClient().getId().equals(id)) comandaRepo.delete(c); }
        clientRepo.deleteById(id); return "redirect:/admin";
    }

    @GetMapping("/admin/delete/comanda")
    public String deleteComanda(@RequestParam Long idClient, @RequestParam Long idProdus) {
        com.magazin.manager.entity.ComandaId cheie = new com.magazin.manager.entity.ComandaId(idClient, idProdus);

        comandaRepo.deleteById(cheie);

        return "redirect:/admin";
    }

    @GetMapping("/comenzi/nou")
    public String formComanda(Model model, HttpSession session) {
        if (session.getAttribute("cos") == null) session.setAttribute("cos", new ArrayList<ElementCos>());

        model.addAttribute("totiClientii", clientRepo.findAll());
        model.addAttribute("toateProdusele", produsRepo.findAll());
        model.addAttribute("cosCumparaturi", session.getAttribute("cos"));

        model.addAttribute("clientCurent", session.getAttribute("clientCurent"));

        model.addAttribute("comanda", new Comanda());

        return "comanda_noua";
    }

    @PostMapping("/comenzi/set-client")
    public String setClient(@RequestParam Long idClient, HttpSession session) {
        Client c = clientRepo.findById(idClient).orElse(null);
        if (c != null) {
            session.setAttribute("clientCurent", c);
        }
        return "redirect:/comenzi/nou";
    }

    @GetMapping("/comenzi/reset")
    public String resetComanda(HttpSession session) {
        session.removeAttribute("clientCurent");
        session.setAttribute("cos", new ArrayList<ElementCos>());
        return "redirect:/comenzi/nou";
    }

    @PostMapping("/comenzi/adauga-in-cos")
    public String adaugaInCos(@ModelAttribute Comanda comandaTemp, HttpSession session) {
        Produs p = produsRepo.findById(comandaTemp.getProdus().getId()).orElse(null);

        if (p != null) {
            if (comandaTemp.getCantitate() > p.getStoc()) {
                return "redirect:/comenzi/nou?error=stoc_insuficient";
            }
            List<ElementCos> cos = (List<ElementCos>) session.getAttribute("cos");
            if (cos == null) cos = new ArrayList<>();
            cos.add(new ElementCos(p, comandaTemp.getCantitate()));
            session.setAttribute("cos", cos);
        }
        return "redirect:/comenzi/nou";
    }

    @GetMapping("/comenzi/goleste-cos")
    public String golesteCos(HttpSession session) {
        session.setAttribute("cos", new ArrayList<ElementCos>());
        return "redirect:/comenzi/nou";
    }

    @GetMapping("/comenzi/sterge-item/{id}")
    public String stergeItemCos(@PathVariable Long id, HttpSession session) {
        List<ElementCos> cos = (List<ElementCos>) session.getAttribute("cos");
        if (cos != null) {
            cos.removeIf(item -> item.getProdus().getId().equals(id));
            session.setAttribute("cos", cos);
        }
        return "redirect:/comenzi/nou";
    }
    @PostMapping("/comenzi/finalizeaza")
    public String finalizeazaComanda(HttpSession session) {
        List<ElementCos> cos = (List<ElementCos>) session.getAttribute("cos");
        Client client = (Client) session.getAttribute("clientCurent");

        if (cos != null && !cos.isEmpty() && client != null) {
            for (ElementCos item : cos) {
                Comanda nouaComanda = new Comanda();
                nouaComanda.setClient(client);
                nouaComanda.setProdus(item.getProdus());
                nouaComanda.setCantitate(item.getCantitate());

                comandaRepo.save(nouaComanda);

                Produs p = item.getProdus();
                p.setStoc(p.getStoc() - item.getCantitate());
                produsRepo.save(p);
            }
            session.removeAttribute("clientCurent");
            session.setAttribute("cos", new ArrayList<ElementCos>());
        }

        return "redirect:/selection";
    }

    @GetMapping("/clienti/nou")
    public String formClient(Model model) { model.addAttribute("client", new Client()); return "client_nou"; }
    @PostMapping("/clienti/save")
    public String saveClient(@ModelAttribute Client client) { clientRepo.save(client); return "redirect:/selection"; }
    @GetMapping("/produse/nou")
    public String formProdus(Model model) { model.addAttribute("produs", new Produs()); return "produs_nou"; }
    @PostMapping("/produse/save")
    public String saveProdus(@ModelAttribute Produs produs) { produsRepo.save(produs); return "redirect:/selection"; }
}

@Data
class ElementCos {
    private Produs produs;
    private Integer cantitate;
    public ElementCos(Produs p, Integer c) { this.produs = p; this.cantitate = c; }
}