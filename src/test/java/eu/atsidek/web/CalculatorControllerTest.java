package eu.atsidek.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import eu.atsidek.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CalculatorControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void indexRendersWithResult() throws Exception {
        mvc.perform(get("/skaiciuokle"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Iš viso mokesčių")));
    }

    @Test
    void calculateReturnsFragmentWithLithuanianNumbers() throws Exception {
        mvc.perform(post("/calculate").header("HX-Request", "true").param("revenue", "30 000").param("method", "FLAT_30"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("4 875,50 €")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<html"))));
    }

    @Test
    void defaultYearIs2027WithProvisionalSodraNote() throws Exception {
        mvc.perform(get("/skaiciuokle"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Rezultatas, 2027 m.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("86,90")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("dar nepaskelbė")));
    }

    @Test
    void year2026StillAvailable() throws Exception {
        mvc.perform(post("/calculate").header("HX-Request", "true").param("revenue", "12000").param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Rezultatas, 2026 m.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("2 332,27 €")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("dar nepaskelbė"))));
    }

    @Test
    void childCreditShownFor2027() throws Exception {
        mvc.perform(post("/calculate").header("HX-Request", "true").param("revenue", "30000").param("year", "2027")
                        .param("children", "2"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("4 457,90 €")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Vaiko GPM kreditas")));
    }

    @Test
    void badYearAndChildrenFallBackToDefaults() throws Exception {
        mvc.perform(post("/calculate").header("HX-Request", "true").param("revenue", "30000")
                        .param("year", "1999").param("children", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Rezultatas, 2027 m.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("4 875,50 €")));
        mvc.perform(post("/calculate").header("HX-Request", "true").param("revenue", "30000")
                        .param("year", "abc").param("children", "xyz"))
                .andExpect(status().isOk());
    }

    @Test
    void privacyPageRenders() throws Exception {
        mvc.perform(get("/privatumas"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Privatumo politika")));
    }

    @Test
    void garbageInputDoesNotBreak() throws Exception {
        mvc.perform(post("/calculate").param("revenue", "abc").param("otherIncome", "-5"))
                .andExpect(status().isOk());
    }

    @Test
    void seoFilesAndCanonicalPresent() throws Exception {
        mvc.perform(get("/robots.txt")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Sitemap: https://atsidek.eu/sitemap.xml")));
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk());
        mvc.perform(get("/skaiciuokle")).andExpect(content().string(org.hamcrest.Matchers.containsString("rel=\"canonical\" href=\"https://atsidek.eu/skaiciuokle\"")));
        // Pagrindinį puslapį „/“ rodo Java (meniu), o rezultatą į #result įdeda AI asistento servisas
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("hx-post=\"/asistentas\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/suvestine\"")));
    }

    /** B6.6: AGENT_CHAT_ENABLED=false (numatyta) - senas /asistentas kelias nepakitęs, be pokalbio UI. */
    @Test
    void homeShowsOldFormAndNoChatUiWhenAgentChatDisabled() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("hx-post=\"/asistentas\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("id=\"chat-form\""))));
    }

    @Test
    void articleRenders() throws Exception {
        mvc.perform(get("/straipsniai/30-proc-ar-faktines-islaidos")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("4 876,31 €")));
    }

    @Test
    void article2027Renders() throws Exception {
        mvc.perform(get("/straipsniai/kiek-atsideti-mokesciams-2027")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("208,80 €")));
    }
}
