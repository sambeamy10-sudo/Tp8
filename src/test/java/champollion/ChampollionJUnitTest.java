package champollion;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;
	LocalDate date;

	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");
		salle = new Salle("B12", 30);
		date = LocalDate.of(2026, 12, 11);
	}

	private Intervention intervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(date, 8, duree, salle, ue, type, untel);
	}

	// ---------- Tests fournis ----------

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
			"Un nouvel enseignant doit avoir 0 heures prévues");
	}

	@Test
	public void testAjouteHeures() {
		// 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertEquals(10, untel.heuresPrevuesPourUE(uml),
			"L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
		untel.ajouteEnseignement(uml, 0, 20, 0);
		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
			"L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
	}

	// ---------- heuresPrevues / heuresPrevuesPourUE ----------

	@Test
	public void testEquivalentTD() {
		untel.ajouteEnseignement(uml, 10, 0, 0);   // 10 CM = 15
		assertEquals(15, untel.heuresPrevuesPourUE(uml));
		untel.ajouteEnseignement(java, 0, 0, 20);  // 20 TP = 15
		assertEquals(15, untel.heuresPrevuesPourUE(java));
		assertEquals(30, untel.heuresPrevues(), "Total sur toutes les UE");
	}

	@Test
	public void testArrondi() {
		untel.ajouteEnseignement(uml, 1, 0, 0);   // 1,5 -> 2
		assertEquals(2, untel.heuresPrevues());
		untel.ajouteEnseignement(java, 0, 0, 1);  // 1,5 + 0,75 = 2,25 -> 2
		assertEquals(2, untel.heuresPrevues());
		assertEquals(1, untel.heuresPrevuesPourUE(java), "0,75 arrondi à 1");
	}

	@Test
	public void testArrondiSurLeTotal() {
		// On arrondit le total, pas chaque UE : 0,75 + 0,75 = 1,5 -> 2 (et non 1 + 1)
		untel.ajouteEnseignement(uml, 0, 0, 1);
		untel.ajouteEnseignement(java, 0, 0, 1);
		assertEquals(2, untel.heuresPrevues());
	}

	@Test
	public void testUESansService() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertEquals(0, untel.heuresPrevuesPourUE(java));
	}

	@Test
	public void testVolumeNegatifInterdit() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, -1, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, -1, 0));
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, 0, -1));
		assertEquals(0, untel.heuresPrevues(), "Rien ne doit avoir été ajouté");
	}

	// ---------- enSousService ----------

	@Test
	public void testSousService() {
		assertTrue(untel.enSousService());
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService(), "191h < 192h");
		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.enSousService(), "192h n'est pas un sous-service");
	}

	// ---------- ajouteIntervention / resteAPlanifier ----------

	@Test
	public void testResteAPlanifier() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.TD), "Pas de service dans cette UE");

		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));
		assertEquals(15, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM), "Les autres types ne bougent pas");
		assertEquals(2, untel.getInterventionsPlanifiees().size());
	}

	@Test
	public void testResteAPlanifierIgnoreAutresUE() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		untel.ajouteEnseignement(java, 0, 10, 0);
		untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 4));
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(6, untel.resteAPlanifier(java, TypeIntervention.TD));
	}

	@Test
	public void testPlanifierExactementLeServicePrevu() {
		untel.ajouteEnseignement(uml, 4, 0, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 4));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));
	}

	@Test
	public void testDepassementServiceInterdit() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));
		assertThrows(IllegalStateException.class,
			() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2)),
			"3h + 2h dépasse les 4h prévues");
		assertEquals(1, untel.resteAPlanifier(uml, TypeIntervention.TD), "L'intervention refusée n'est pas comptée");
	}

	@Test
	public void testTypeNonPrevuInterdit() {
		untel.ajouteEnseignement(uml, 0, 10, 0); // aucun TP prévu
		assertThrows(IllegalStateException.class,
			() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TP, 1)));
	}

	@Test
	public void testUENonPrevueInterdite() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertThrows(IllegalArgumentException.class,
			() -> untel.ajouteIntervention(intervention(java, TypeIntervention.TD, 1)));
	}

	@Test
	public void testInterventionDUnAutreEnseignantInterdite() {
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		untel.ajouteEnseignement(uml, 0, 10, 0);
		Intervention i = new Intervention(date, 8, 2, salle, uml, TypeIntervention.TD, autre);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(i));
	}

	@Test
	public void testInterventionAnnuleeNonComptee() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		Intervention i = intervention(uml, TypeIntervention.TD, 4);
		untel.ajouteIntervention(i);
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
		i.setAnnulee(true);
		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD));
		// on peut donc replanifier
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 4));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testListeInterventionsNonModifiable() {
		assertThrows(UnsupportedOperationException.class,
			() -> untel.getInterventionsPlanifiees().add(intervention(uml, TypeIntervention.TD, 1)));
	}

	// ---------- Autres classes ----------

	@Test
	public void testIntervention() {
		Intervention i = intervention(uml, TypeIntervention.CM, 2);
		assertEquals(date, i.getDebut());
		assertEquals(8, i.getHeureDebut());
		assertEquals(2, i.getDuree());
		assertSame(salle, i.getLieu());
		assertSame(uml, i.getMatiere());
		assertEquals(TypeIntervention.CM, i.getType());
		assertSame(untel, i.getIntervenant());
		assertFalse(i.isAnnulee(), "Une intervention n'est pas annulée par défaut");
		assertThrows(IllegalArgumentException.class, () -> intervention(uml, TypeIntervention.CM, 0));
	}

	@Test
	public void testSalleEtPersonne() {
		assertEquals("B12", salle.getIntitule());
		assertEquals(30, salle.getCapacite());
		assertEquals("untel", untel.getNom());
		assertEquals("untel@gmail.com", untel.getEmail());
	}

	@Test
	public void testUE() {
		uml.setHeuresCM(10);
		uml.setHeuresTD(20);
		uml.setHeuresTP(30);
		assertEquals("UML", uml.getIntitule());
		assertEquals(10, uml.getHeuresCM());
		assertEquals(20, uml.getHeuresTD());
		assertEquals(30, uml.getHeuresTP());
	}

	@Test
	public void testServicePrevu() {
		ServicePrevu s = new ServicePrevu(untel, uml);
		s.ajouteVolumes(1, 2, 3);
		assertSame(untel, s.getEnseignant());
		assertSame(uml, s.getUe());
		assertEquals(1, s.getVolumeCM());
		assertEquals(2, s.getVolumeTD());
		assertEquals(3, s.getVolumeTP());
		assertEquals(1.5 + 2 + 2.25, s.equivalentTD(), 1e-9);
	}
}
