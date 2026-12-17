
package com.exemplu.controller;

import com.exemplu.entity.Carte;
import com.exemplu.repository.CarteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class CarteWebController {

    @Autowired
    private CarteRepository repository;

    // Afisam pagina initiala, cerere GET
    @GetMapping("/lista-carti")
    public String listaCarti(Model model) {

        List<Carte> carti = repository.findAll();

        model.addAttribute("carti", carti);
        model.addAttribute("mesaj", "Lista cartilor preluate prin repository");

        return "carti";
    }

    // Efectuarea operatiilor, cerere POST
    @PostMapping("/operatii")
    public String operatii(
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) String titlu,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String adauga,
            @RequestParam(required = false) String modifica,
            @RequestParam(required = false) String sterge,
            @RequestParam(required = false) String filtreaza,
            Model model) {

        String mesaj = "";

        // Adaugarea unei carti
        if (adauga != null) {
            if (isbn == null || isbn.isBlank()
                    || titlu == null || titlu.isBlank()
                    || autor == null || autor.isBlank()) {

                mesaj = "Adaugarea nu se realizeaza daca nu se completeaza toate caracteristicile!";

            } else if (repository.existsById(isbn)) {

                mesaj = "Exista deja o carte cu acest ISBN!";

            } else {

                Carte carte = new Carte(isbn, titlu, autor);

                repository.save(carte);

                mesaj = "Adaugare reusita!";
            }
        }

        // Modificarea unei carti
        else if (modifica != null) {

            // Verificam mai intai daca ISBN-ul a fost completat
            if (isbn == null || isbn.isBlank()) {

                mesaj = "Introduceti ISBN-ul cartii pe care doriti sa o modificati!";

            } else {

                // Cautam cartea doar daca ISBN-ul este valid
                Optional<Carte> carteGasita = repository.findById(isbn);

                if (carteGasita.isEmpty()) {

                    mesaj = "Nu se gaseste nici o carte cu isbn-ul introdus!";

                } else {

                    Carte carte = carteGasita.get();

                    if (titlu != null && !titlu.isBlank()) {
                        carte.setTitlu(titlu);
                    }

                    if (autor != null && !autor.isBlank()) {
                        carte.setAutor(autor);
                    }

                    repository.save(carte);

                    mesaj = "Cartea cu ISBN-ul " + isbn + " a fost modificata!";
                }
            }
        }

        // Stergerea unei carti
        else if (sterge != null) {

            if (isbn == null || isbn.isBlank() || !repository.existsById(isbn)) {

                mesaj = "Nu exista nici o carte cu ISBN-ul introdus!";

            } else {

                repository.deleteById(isbn);

                mesaj = "Cartea cu ISBN-ul " + isbn + " a fost stearsa!";
            }
        }

        // Filtrarea dupa autor
        else if (filtreaza != null) {

            if (autor == null || autor.isBlank()) {

                mesaj = "Nu ati introdus autorul. Se afiseaza toate cartile!";

            } else {

                mesaj = "Cartile urmatoare apartin autorului " + autor + ".";
            }
        }

        List<Carte> carti;

        // Stabilirea listei de carti care va fi afisata
        if (filtreaza != null && autor != null && !autor.isBlank()) {

            // Varianta cu Stream API
            List<Carte> toateCartile = repository.findAll();

            carti = toateCartile.stream()
                    .filter(carte -> carte.getAutor().toLowerCase()
                            .contains(autor.toLowerCase()))
                    .collect(Collectors.toList());

        } else {

            carti = repository.findAll();
        }

        model.addAttribute("carti", carti);
        model.addAttribute("mesaj", mesaj);

        return "carti";
    }
}
