package eu.atsidek.engine;

import java.math.BigDecimal;
import java.util.List;

/**
 * Vienų metų mokesčių taisyklių parametrai. Kiekvienais metais pridedama nauja versija
 * (pvz. {@link #RULES_2026}), todėl senus rezultatus visada galima paaiškinti.
 */
public record TaxRules(
        int year,
        BigDecimal vdu,
        BigDecimal vsdRate,
        BigDecimal psdRate,
        BigDecimal pensionAccumulationRate,
        BigDecimal sodraBaseShare,
        BigDecimal minMonthlyPsd,
        BigDecimal sodraCeilingVdu,
        BigDecimal expenseFlatShare,
        BigDecimal creditMax,
        BigDecimal creditPhaseOutStart,
        BigDecimal creditPhaseOutEnd,
        BigDecimal bracket1Vdu,
        BigDecimal bracket2Vdu,
        BigDecimal rate1,
        BigDecimal rate2,
        BigDecimal rate3,
        BigDecimal childCredit,
        boolean sodraProvisional) {

    /** Metai, kurie rodomi pagal nutylėjimą (skaičiuoklėje ir API, kai metai nenurodyti). */
    public static final int DEFAULT_YEAR = 2027;

    /**
     * Parametrai sutikrinti su VMI/Sodros individualios veiklos skaičiuokle (2026-10-23, žr.
     * VERIFIKAVIMO-REZULTATAI.md). Pajamų mokesčio kreditas: iki 20 000 € – 0,15·P; 20 000–42 500 € –
     * 0,15·P − P·(P − 20 000)·0,15/22 500; virš 42 500 € – nėra. GPMĮ 18-2 str.
     */
    public static final TaxRules RULES_2026 = new TaxRules(
            2026,
            new BigDecimal("2312.15"),
            new BigDecimal("0.1252"),
            new BigDecimal("0.0698"),
            new BigDecimal("0.03"),
            new BigDecimal("0.9"),
            new BigDecimal("80.48"),
            new BigDecimal("43"),
            new BigDecimal("0.30"),
            new BigDecimal("0.15"),
            new BigDecimal("20000"),
            new BigDecimal("42500"),
            new BigDecimal("36"),
            new BigDecimal("60"),
            new BigDecimal("0.20"),
            new BigDecimal("0.25"),
            new BigDecimal("0.32"),
            BigDecimal.ZERO,
            false);

    // ---- 2027 m. ----
    // „Sodra“ 2027 m. VSD tarifų ir VDU (draudžiamųjų pajamų) dar nepaskelbė (2026-12-20), todėl kol kas
    // naudojamos 2026 m. reikšmės. KAI PASKELBS: pakeisk šias tris konstantas ir SODRA_PROVISIONAL_2027
    // nustatyk į false (dingsta „preliminaru“ pastaba skaičiuoklėje). Kitų vietų keisti nereikia.
    static final BigDecimal VDU_2027 = new BigDecimal("2312.15");
    static final BigDecimal VSD_RATE_2027 = new BigDecimal("0.1252");
    static final BigDecimal PSD_RATE_2027 = new BigDecimal("0.0698");
    static final boolean SODRA_PROVISIONAL_2027 = true;
    /** MMA 2027 m. – 1 245 €; minimali PSD = 6,98 % × MMA = 86,90 €/mėn. */
    static final BigDecimal MIN_MONTHLY_PSD_2027 = new BigDecimal("86.90");
    /**
     * Papildomas pajamų mokesčio kreditas IV vykdantiems tėvams: 208,80 € už kiekvieną vaiką iki 18 m. (iki 23 m.,
     * jei mokosi bendrojo ugdymo įstaigoje). Taikomas tik metinėje deklaracijoje, vienam iš tėvų.
     * Šaltinis: VMI „Nuo 2027 m. lengvatos vaikus auginantiems tėvams“.
     */
    static final BigDecimal CHILD_CREDIT_2027 = new BigDecimal("208.80");

    /** GPM ir IV kreditas nepakitę nuo 2026 m.; skiriasi minimali PSD, vaiko kreditas ir (vėliau) Sodros dydžiai. */
    public static final TaxRules RULES_2027 = new TaxRules(
            2027,
            VDU_2027,
            VSD_RATE_2027,
            PSD_RATE_2027,
            new BigDecimal("0.03"),
            new BigDecimal("0.9"),
            MIN_MONTHLY_PSD_2027,
            new BigDecimal("43"),
            new BigDecimal("0.30"),
            new BigDecimal("0.15"),
            new BigDecimal("20000"),
            new BigDecimal("42500"),
            new BigDecimal("36"),
            new BigDecimal("60"),
            new BigDecimal("0.20"),
            new BigDecimal("0.25"),
            new BigDecimal("0.32"),
            CHILD_CREDIT_2027,
            SODRA_PROVISIONAL_2027);

    private static final List<TaxRules> ALL = List.of(RULES_2026, RULES_2027);

    /** Palaikomi metai didėjimo tvarka. */
    public static List<Integer> supportedYears() {
        return ALL.stream().map(TaxRules::year).toList();
    }

    public static boolean isSupported(int year) {
        return ALL.stream().anyMatch(r -> r.year() == year);
    }

    /** Taisyklės nurodytiems metams; nepalaikomiems metams – {@link #DEFAULT_YEAR} taisyklės. */
    public static TaxRules forYear(int year) {
        return ALL.stream().filter(r -> r.year() == year).findFirst()
                .orElseGet(() -> forYear(DEFAULT_YEAR));
    }
}
