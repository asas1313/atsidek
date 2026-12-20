package eu.atsidek.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 2027 m. taisyklės: minimali PSD 86,90 € (MMA 1 245 €), vaiko GPM kreditas 208,80 €, GPM ir IV kreditas
 * nepakitę. Sodros VSD tarifas ir VDU kol kas 2026 m. (preliminaru). Lentelė sutampa su straipsniu
 * „Kiek atsidėti mokesčiams 2027 m.“.
 */
class TaxEngine2027Test {

    private final TaxEngine engine = TaxEngine.forYear(2027);

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    private static TaxInput flat(String revenue, int children) {
        return new TaxInput(d(revenue), ExpenseMethod.FLAT_30, BigDecimal.ZERO, BigDecimal.ZERO, false, 12, children);
    }

    private void assertRow(String revenue, String gpm, String vsd, String psd, String total) {
        TaxResult r = engine.calculate(flat(revenue, 0));
        assertEquals(2027, r.ruleYear());
        assertEquals(d(gpm), r.gpm(), "GPM " + revenue);
        assertEquals(d(vsd), r.vsd(), "VSD " + revenue);
        assertEquals(d(psd), r.psd(), "PSD " + revenue);
        assertEquals(d(total), r.total(), "iš viso " + revenue);
    }

    @Test
    void articleTable() {
        assertRow("12000", "420.00", "946.51", "1042.80", "2409.31");
        assertRow("20000", "700.00", "1577.52", "1042.80", "3320.32");
        assertRow("30000", "1190.00", "2366.28", "1319.22", "4875.50");
        assertRow("45000", "3990.00", "3549.42", "1978.83", "9518.25");
        assertRow("60000", "8260.00", "4732.56", "2638.44", "15631.00");
    }

    @Test
    void minimumPsdDifferenceVs2026Is7704() {
        TaxResult y26 = TaxEngine.forYear(2026).calculate(flat("12000", 0));
        TaxResult y27 = engine.calculate(flat("12000", 0));
        assertEquals(d("77.04"), y27.total().subtract(y26.total()));
    }

    @Test
    void childCreditReducesGpm() {
        // straipsnio pavyzdys: 30 000 €, du vaikai -> GPM 1 190 − 2 × 208,80 = 772,40; iš viso 4 457,90
        TaxResult r = engine.calculate(flat("30000", 2));
        assertEquals(d("417.60"), r.childCredit());
        assertEquals(d("772.40"), r.gpm());
        assertEquals(d("4457.90"), r.total());
    }

    @Test
    void childCreditNeverMakesGpmNegative() {
        // 2 000 € pajamų: GPM 70 €, 3 vaikai -> kreditas apribojamas iki 70 €
        TaxResult r = engine.calculate(flat("2000", 3));
        assertEquals(d("70.00"), r.childCredit());
        assertEquals(d("0.00"), r.gpm());
    }

    @Test
    void childCreditAppliesToActualMethodToo() {
        TaxInput in = new TaxInput(d("30000"), ExpenseMethod.ACTUAL, d("5000"), BigDecimal.ZERO, false, 12, 1);
        TaxResult with = engine.calculate(in);
        TaxResult without = engine.calculate(in.withMethod(ExpenseMethod.ACTUAL).withChildren(0));
        assertEquals(d("208.80"), with.childCredit());
        assertEquals(without.gpm().subtract(d("208.80")), with.gpm());
    }

    @Test
    void noChildCreditIn2026() {
        TaxResult r = TaxEngine.forYear(2026).calculate(flat("30000", 2));
        assertEquals(d("0.00"), r.childCredit());
        assertEquals(d("1190.00"), r.gpm());
    }

    @Test
    void childrenClamped() {
        assertEquals(0, flat("1000", -3).children());
        assertEquals(TaxInput.MAX_CHILDREN, flat("1000", 99).children());
    }

    @Test
    void rulesLookup() {
        assertEquals(List.of(2026, 2027), TaxRules.supportedYears());
        assertSame(TaxRules.RULES_2026, TaxRules.forYear(2026));
        assertSame(TaxRules.RULES_2027, TaxRules.forYear(2027));
        assertSame(TaxRules.forYear(TaxRules.DEFAULT_YEAR), TaxRules.forYear(1999));
        assertTrue(TaxRules.RULES_2027.sodraProvisional(), "kol Sodra nepaskelbė 2027 m. dydžių");
        assertEquals(d("86.90"), TaxRules.RULES_2027.minMonthlyPsd());
    }
}
