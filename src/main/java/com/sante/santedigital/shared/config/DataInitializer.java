package com.sante.santedigital.shared.config;

import com.sante.santedigital.auth.Role;
import com.sante.santedigital.auth.Utilisateur;
import com.sante.santedigital.auth.UtilisateurRepository;
import com.sante.santedigital.consultation.Consultation;
import com.sante.santedigital.consultation.ConsultationRepository;
import com.sante.santedigital.laboratoire.model.DemandeAnalyse;
import com.sante.santedigital.laboratoire.model.ResultatAnalyse;
import com.sante.santedigital.laboratoire.repository.DemandeAnalyseRepository;
import com.sante.santedigital.laboratoire.repository.ResultatAnalyseRepository;
import com.sante.santedigital.medecin.Medecin;
import com.sante.santedigital.medecin.MedecinRepository;
import com.sante.santedigital.ordonnance.Ordonnance;
import com.sante.santedigital.ordonnance.OrdonnanceRepository;
import com.sante.santedigital.ordonnance.StatutOrdonnance;
import com.sante.santedigital.patient.Patient;
import com.sante.santedigital.patient.PatientRepository;
import com.sante.santedigital.pharmacie.model.Dispensation;
import com.sante.santedigital.pharmacie.model.Pharmacie;
import com.sante.santedigital.pharmacie.repository.DispensationRepository;
import com.sante.santedigital.pharmacie.repository.PharmacieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository     userRepo;
    private final PasswordEncoder           encoder;
    private final PatientRepository         patientRepo;
    private final MedecinRepository         medecinRepo;
    private final ConsultationRepository    consultationRepo;
    private final OrdonnanceRepository      ordonnanceRepo;
    private final DemandeAnalyseRepository  demandeRepo;
    private final ResultatAnalyseRepository resultatRepo;
    private final PharmacieRepository       pharmacieRepo;
    private final DispensationRepository    dispensationRepo;

    @Override
    public void run(String... args) {
        // Skip seeding if data already exists
        if (patientRepo.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        // ── Médecins ──────────────────────────────────────────────────────────
        Medecin mansouri = medecinRepo.save(Medecin.builder()
                .nom("MANSOURI").prenom("Khalid").specialite("Médecine Générale")
                .numOrdre("MO-12345").telephone("0661234567")
                .email("k.mansouri@clinique.ma").cabinetAdresse("12 Rue Ibn Battouta, Casablanca").build());

        Medecin alami = medecinRepo.save(Medecin.builder()
                .nom("ALAMI").prenom("Samira").specialite("Cardiologie")
                .numOrdre("MO-22890").telephone("0662345678")
                .email("s.alami@cardio.ma").cabinetAdresse("7 Avenue Hassan II, Rabat").build());

        Medecin berrada = medecinRepo.save(Medecin.builder()
                .nom("BERRADA").prenom("Youssef").specialite("Pédiatrie")
                .numOrdre("MO-33101").telephone("0663456789")
                .email("y.berrada@pediatrie.ma").cabinetAdresse("34 Bd Mohammed V, Fès").build());

        // ── Patients ──────────────────────────────────────────────────────────
        Patient hamid = patientRepo.save(Patient.builder()
                .nin("MA-19850312-001").nom("BENALI").prenom("Hamid")
                .dateNaissance(LocalDate.of(1985, 3, 12)).groupeSanguin("A+")
                .telephone("0611223344").email("hamid.benali@gmail.com")
                .adresse("15 Rue des Orangers, Casablanca").build());

        Patient khadija = patientRepo.save(Patient.builder()
                .nin("MA-19920707-002").nom("SAIDI").prenom("Khadija")
                .dateNaissance(LocalDate.of(1992, 7, 7)).groupeSanguin("O-")
                .telephone("0622334455").email("k.saidi@gmail.com")
                .adresse("8 Impasse des Roses, Rabat").build());

        Patient omar = patientRepo.save(Patient.builder()
                .nin("MA-19781120-003").nom("TAHIRI").prenom("Omar")
                .dateNaissance(LocalDate.of(1978, 11, 20)).groupeSanguin("B+")
                .telephone("0633445566").email("o.tahiri@gmail.com")
                .adresse("22 Avenue Al Massira, Marrakech").build());

        Patient fatima = patientRepo.save(Patient.builder()
                .nin("MA-20010503-004").nom("LAMRANI").prenom("Fatima")
                .dateNaissance(LocalDate.of(2001, 5, 3)).groupeSanguin("AB+")
                .telephone("0644556677").email("f.lamrani@gmail.com")
                .adresse("5 Rue Zerktouni, Fès").build());

        Patient yassine = patientRepo.save(Patient.builder()
                .nin("MA-19950915-005").nom("CHAOUI").prenom("Yassine")
                .dateNaissance(LocalDate.of(1995, 9, 15)).groupeSanguin("A-")
                .telephone("0655667788").email("y.chaoui@gmail.com")
                .adresse("11 Bd Zerktouni, Casablanca").build());

        Patient nadia = patientRepo.save(Patient.builder()
                .nin("MA-19881230-006").nom("BENKIRANE").prenom("Nadia")
                .dateNaissance(LocalDate.of(1988, 12, 30)).groupeSanguin("O+")
                .telephone("0666778899").email("n.benkirane@gmail.com")
                .adresse("3 Rue Patrice Lumumba, Casablanca").build());

        // ── Pharmacies ────────────────────────────────────────────────────────
        Pharmacie pharmacieCentrale = pharmacieRepo.save(Pharmacie.builder()
                .nom("Pharmacie Centrale Hassan").adresse("1 Place Hassan II, Casablanca")
                .telephone("0522123456").email("h.ouali@pharma.ma")
                .numAutorisation("PH-2018-001").build());

        Pharmacie pharmacieAtlas = pharmacieRepo.save(Pharmacie.builder()
                .nom("Pharmacie Atlas").adresse("44 Avenue de l'Atlas, Fès")
                .telephone("0535987654").email("atlas.pharma@gmail.com")
                .numAutorisation("PH-2020-042").build());

        // ── Auth users ────────────────────────────────────────────────────────
        seedUser("admin@sante.ma",         "Admin@123",   "Benali",   "Admin",  Role.ADMIN,       null, null, null);
        seedUser("k.mansouri@clinique.ma", "Medecin@123", "MANSOURI", "Khalid", Role.MEDECIN,     mansouri.getMedecinId(), null, null);
        seedUser("hamid.benali@gmail.com", "Patient@123", "BENALI",   "Hamid",  Role.PATIENT,     null, hamid.getPatientId(), null);
        seedUser("h.ouali@pharma.ma",      "Pharma@123",  "Ouali",    "Hassan", Role.PHARMACIEN,  null, null, pharmacieCentrale.getPharmacieId());

        // ── Consultations (spread over last 7 days) ───────────────────────────
        LocalDateTime now = LocalDateTime.now();

        Consultation c1 = consultationRepo.save(Consultation.builder()
                .patientId(hamid.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.minusDays(6).withHour(9).withMinute(0))
                .motif("Douleurs abdominales").diagnosticCim10("K59.0")
                .compteRendu("Patient présentant des douleurs abdominales diffuses. Prescription d'antispasmodiques.").build());

        Consultation c2 = consultationRepo.save(Consultation.builder()
                .patientId(khadija.getPatientId()).medecinId(alami.getMedecinId())
                .dateHeure(now.minusDays(5).withHour(10).withMinute(30))
                .motif("Bilan cardiaque").diagnosticCim10("I10")
                .compteRendu("Hypertension légère, ECG normal. Suivi mensuel recommandé.").build());

        Consultation c3 = consultationRepo.save(Consultation.builder()
                .patientId(omar.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.minusDays(5).withHour(14).withMinute(0))
                .motif("Rhinopharyngite").diagnosticCim10("J00")
                .compteRendu("Infection virale des voies supérieures. Repos et antihistaminiques.").build());

        Consultation c4 = consultationRepo.save(Consultation.builder()
                .patientId(fatima.getPatientId()).medecinId(berrada.getMedecinId())
                .dateHeure(now.minusDays(4).withHour(9).withMinute(15))
                .motif("Fièvre et maux de gorge").diagnosticCim10("J02.9")
                .compteRendu("Angine bactérienne. Amoxicilline 500mg x3/j pendant 7 jours.").build());

        Consultation c5 = consultationRepo.save(Consultation.builder()
                .patientId(yassine.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.minusDays(4).withHour(11).withMinute(0))
                .motif("Suivi diabète").diagnosticCim10("E11.9")
                .compteRendu("Glycémie à jeun 1.42 g/L. Ajustement du traitement Metformine.").build());

        Consultation c6 = consultationRepo.save(Consultation.builder()
                .patientId(nadia.getPatientId()).medecinId(alami.getMedecinId())
                .dateHeure(now.minusDays(3).withHour(10).withMinute(0))
                .motif("Palpitations cardiaques").diagnosticCim10("R00.2")
                .compteRendu("Extrasystoles bénignes. Holter ECG prescrit sur 24h.").build());

        Consultation c7 = consultationRepo.save(Consultation.builder()
                .patientId(hamid.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.minusDays(3).withHour(15).withMinute(30))
                .motif("Contrôle de routine").diagnosticCim10("Z00.0")
                .compteRendu("Bilan annuel. Tension 12/8, poids stable. Résultats biologiques dans la norme.").build());

        Consultation c8 = consultationRepo.save(Consultation.builder()
                .patientId(khadija.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.minusDays(2).withHour(8).withMinute(30))
                .motif("Fatigue chronique").diagnosticCim10("R53.1")
                .compteRendu("NFS prescrite. Suspicion d'anémie ferriprive.").build());

        Consultation c9 = consultationRepo.save(Consultation.builder()
                .patientId(omar.getPatientId()).medecinId(berrada.getMedecinId())
                .dateHeure(now.minusDays(2).withHour(13).withMinute(0))
                .motif("Douleur dorsale").diagnosticCim10("M54.5")
                .compteRendu("Lombalgie mécanique. Kinésithérapie recommandée.").build());

        Consultation c10 = consultationRepo.save(Consultation.builder()
                .patientId(fatima.getPatientId()).medecinId(alami.getMedecinId())
                .dateHeure(now.minusDays(1).withHour(9).withMinute(45))
                .motif("Douleurs thoraciques").diagnosticCim10("R07.9")
                .compteRendu("Douleurs intercostales d'origine musculaire. Anti-inflammatoires prescrits.").build());

        Consultation c11 = consultationRepo.save(Consultation.builder()
                .patientId(yassine.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.minusDays(1).withHour(11).withMinute(30))
                .motif("Allergie saisonnière").diagnosticCim10("J30.1")
                .compteRendu("Rhinite allergique. Cetirizine 10mg/j prescrit.").build());

        Consultation c12 = consultationRepo.save(Consultation.builder()
                .patientId(nadia.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.withHour(9).withMinute(0))
                .motif("Migraine récurrente").diagnosticCim10("G43.9")
                .compteRendu("Migraine commune sans aura. Triptan prescrit.").build());

        Consultation c13 = consultationRepo.save(Consultation.builder()
                .patientId(hamid.getPatientId()).medecinId(alami.getMedecinId())
                .dateHeure(now.withHour(10).withMinute(0))
                .motif("Hypertension artérielle").diagnosticCim10("I10")
                .compteRendu("TA 14/9. Ajustement du traitement antihypertenseur.").build());

        Consultation c14 = consultationRepo.save(Consultation.builder()
                .patientId(khadija.getPatientId()).medecinId(berrada.getMedecinId())
                .dateHeure(now.withHour(14).withMinute(0))
                .motif("Toux persistante").diagnosticCim10("R05")
                .compteRendu("Toux sèche depuis 3 semaines. Radio pulmonaire prescrite.").build());

        Consultation c15 = consultationRepo.save(Consultation.builder()
                .patientId(omar.getPatientId()).medecinId(mansouri.getMedecinId())
                .dateHeure(now.withHour(15).withMinute(30))
                .motif("Céphalées").diagnosticCim10("G44.3")
                .compteRendu("Céphalées de tension. Paracétamol et relaxation.").build());

        // ── Ordonnances ───────────────────────────────────────────────────────
        Ordonnance o1 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c1.getConsultationId()).patientId(hamid.getPatientId())
                .dateExpiration(LocalDate.now().plusDays(25))
                .statut(StatutOrdonnance.ACTIVE).build());

        Ordonnance o2 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c2.getConsultationId()).patientId(khadija.getPatientId())
                .dateExpiration(LocalDate.now().plusDays(60))
                .statut(StatutOrdonnance.ACTIVE).build());

        Ordonnance o3 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c4.getConsultationId()).patientId(fatima.getPatientId())
                .dateExpiration(LocalDate.now().plusDays(5))
                .statut(StatutOrdonnance.ACTIVE).build());

        Ordonnance o4 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c5.getConsultationId()).patientId(yassine.getPatientId())
                .dateExpiration(LocalDate.now().plusDays(90))
                .statut(StatutOrdonnance.ACTIVE).build());

        Ordonnance o5 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c6.getConsultationId()).patientId(nadia.getPatientId())
                .dateExpiration(LocalDate.now().plusDays(14))
                .statut(StatutOrdonnance.ACTIVE).build());

        Ordonnance o6 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c3.getConsultationId()).patientId(omar.getPatientId())
                .dateExpiration(LocalDate.now().minusDays(10))
                .statut(StatutOrdonnance.USED).build());

        Ordonnance o7 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c7.getConsultationId()).patientId(hamid.getPatientId())
                .dateExpiration(LocalDate.now().minusDays(5))
                .statut(StatutOrdonnance.EXPIRED).build());

        Ordonnance o8 = ordonnanceRepo.save(Ordonnance.builder()
                .consultationId(c9.getConsultationId()).patientId(omar.getPatientId())
                .dateExpiration(LocalDate.now().plusDays(30))
                .statut(StatutOrdonnance.ACTIVE).build());

        // ── Demandes d'analyse ────────────────────────────────────────────────
        DemandeAnalyse d1 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c8.getConsultationId()).patientId(khadija.getPatientId())
                .typeAnalyse("NFS").statut("EN_COURS").build());

        DemandeAnalyse d2 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c5.getConsultationId()).patientId(yassine.getPatientId())
                .typeAnalyse("Glycémie à jeun").statut("TERMINE").build());

        DemandeAnalyse d3 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c13.getConsultationId()).patientId(hamid.getPatientId())
                .typeAnalyse("Bilan lipidique").statut("EN_ATTENTE").build());

        DemandeAnalyse d4 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c6.getConsultationId()).patientId(nadia.getPatientId())
                .typeAnalyse("Holter ECG 24h").statut("EN_COURS").build());

        DemandeAnalyse d5 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c14.getConsultationId()).patientId(khadija.getPatientId())
                .typeAnalyse("Radiographie thoracique").statut("EN_ATTENTE").build());

        DemandeAnalyse d6 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c2.getConsultationId()).patientId(khadija.getPatientId())
                .typeAnalyse("Bilan cardiaque").statut("TERMINE").build());

        DemandeAnalyse d7 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c1.getConsultationId()).patientId(hamid.getPatientId())
                .typeAnalyse("Coproculture").statut("TERMINE").build());

        DemandeAnalyse d8 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c10.getConsultationId()).patientId(fatima.getPatientId())
                .typeAnalyse("ECG").statut("EN_ATTENTE").build());

        DemandeAnalyse d9 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c15.getConsultationId()).patientId(omar.getPatientId())
                .typeAnalyse("IRM cérébrale").statut("EN_ATTENTE").build());

        DemandeAnalyse d10 = demandeRepo.save(DemandeAnalyse.builder()
                .consultationId(c11.getConsultationId()).patientId(yassine.getPatientId())
                .typeAnalyse("PCR allergènes").statut("TERMINE").build());

        // ── Résultats d'analyse ───────────────────────────────────────────────
        resultatRepo.save(ResultatAnalyse.builder()
                .demandeId(d2.getDemandeId())
                .valeursJson("{\"glycémie_jeun\": \"1.42 g/L\", \"HbA1c\": \"7.2%\", \"norme\": \"0.7-1.1 g/L\"}")
                .alerteCritique(false).build());

        resultatRepo.save(ResultatAnalyse.builder()
                .demandeId(d6.getDemandeId())
                .valeursJson("{\"ECG\": \"Rythme sinusal\", \"fréquence\": \"78 bpm\", \"QRS\": \"normal\", \"IT\": \"normal\"}")
                .alerteCritique(false).build());

        resultatRepo.save(ResultatAnalyse.builder()
                .demandeId(d7.getDemandeId())
                .valeursJson("{\"leucocytes\": \"11200/mm³\", \"résultat\": \"Campylobacter jejuni positif\", \"antibiogramme\": \"sensible Ciprofloxacine\"}")
                .alerteCritique(false).build());

        resultatRepo.save(ResultatAnalyse.builder()
                .demandeId(d10.getDemandeId())
                .valeursJson("{\"IgE_totales\": \"450 kU/L\", \"acariens\": \"++\", \"pollens\": \"+\", \"arachides\": \"-\"}")
                .alerteCritique(false).build());

        // Critical result — triggers the alert banner in the admin dashboard
        resultatRepo.save(ResultatAnalyse.builder()
                .demandeId(d1.getDemandeId())
                .valeursJson("{\"Hb\": \"5.8 g/dL\", \"Hte\": \"17%\", \"Plaquettes\": \"42000/mm³\", \"GB\": \"1200/mm³\", \"état\": \"PANCYTOPÉNIE — intervention urgente requise\"}")
                .alerteCritique(true).build());

        // ── Dispensations ─────────────────────────────────────────────────────
        dispensationRepo.save(Dispensation.builder()
                .ordonnanceId(o6.getOrdonnanceId()).pharmacieId(pharmacieCentrale.getPharmacieId())
                .interactionsOk(true).pharmacienNom("Hassan Ouali").build());

        dispensationRepo.save(Dispensation.builder()
                .ordonnanceId(o7.getOrdonnanceId()).pharmacieId(pharmacieCentrale.getPharmacieId())
                .interactionsOk(true).pharmacienNom("Hassan Ouali").build());

        dispensationRepo.save(Dispensation.builder()
                .ordonnanceId(o8.getOrdonnanceId()).pharmacieId(pharmacieAtlas.getPharmacieId())
                .interactionsOk(false).pharmacienNom("Rajaa Filali").build());

        log.info("Seed complete: 6 patients, 3 médecins, 15 consultations, 8 ordonnances, 10 demandes, 5 résultats, 2 pharmacies, 3 dispensations.");
    }

    private void seedUser(String email, String rawPwd, String nom, String prenom, Role role,
                          Long medecinId, Long patientId, Long pharmacieId) {
        if (userRepo.existsByEmail(email)) return;
        userRepo.save(Utilisateur.builder()
                .nom(nom).prenom(prenom).email(email)
                .passwordHash(encoder.encode(rawPwd))
                .role(role)
                .medecinId(medecinId)
                .patientId(patientId)
                .pharmacieId(pharmacieId)
                .enabled(true).build());
        log.info("Seeded user: {} [{}]", email, role);
    }
}
