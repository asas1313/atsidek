package eu.atsidek.web;

import eu.atsidek.engine.TaxComparison;
import eu.atsidek.engine.TaxEngine;
import eu.atsidek.engine.TaxRules;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@Controller
public class CalculatorController {

    /**
     * Pagrindinis puslapis (meniu, SEO, forma). Rezultato fragmentą POST /asistentas grąžina atskiras
     * AI asistento servisas (žr. assistant/ ir Caddyfile).
     */
    @GetMapping("/")
    public String home() {
        return "asistentas";
    }

    @GetMapping("/skaiciuokle")
    public String index(@ModelAttribute("form") CalculatorForm form, Model model) {
        addComparison(form, model);
        return "index";
    }

    /** htmx: grąžina tik rezultato fragmentą. */
    @PostMapping("/calculate")
    public String calculate(@ModelAttribute("form") CalculatorForm form, Model model,
                            @RequestHeader(value = "HX-Request", required = false) String hx) {
        addComparison(form, model);
        return hx != null ? "index :: result" : "index";
    }

    @GetMapping("/straipsniai/30-proc-ar-faktines-islaidos")
    public String article30() {
        return "straipsnis-30-proc";
    }

    @GetMapping("/straipsniai/kiek-atsideti-mokesciams-2027")
    public String article2027() {
        return "straipsnis-2027";
    }

    @GetMapping("/privatumas")
    public String privacy(Model model,
                          @Value("${atsidek.controller-name:[PRIVALOMA UŽPILDYTI: valdytojo pavadinimas]}") String name,
                          @Value("${atsidek.contact-email:[PRIVALOMA UŽPILDYTI: el. paštas]}") String email) {
        model.addAttribute("controllerName", name);
        model.addAttribute("contactEmail", email);
        return "privatumas";
    }

    private void addComparison(CalculatorForm form, Model model) {
        TaxEngine engine = TaxEngine.forYear(form.getYear());
        TaxComparison c = engine.compare(form.toInput());
        model.addAttribute("rules", engine.rules());
        model.addAttribute("years", TaxRules.supportedYears());
        model.addAttribute("c", c);
        boolean actual = form.toInput().method() == eu.atsidek.engine.ExpenseMethod.ACTUAL;
        model.addAttribute("r", actual ? c.actual() : c.flat());
        model.addAttribute("hasActual", form.toInput().actualExpenses().signum() > 0);
        model.addAttribute("saving", c.flat().total().subtract(c.actual().total()));
    }
}
