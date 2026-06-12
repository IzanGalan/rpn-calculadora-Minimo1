import manager.MathManager;
import manager.MathManagerImpl;
import models.Estudiante;
import models.Instituto;
import models.Operacion;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class MathManagerTest {

    private MathManagerImpl manager;

    @Before
    public void setUp() throws Exception {
        this.manager = (MathManagerImpl) MathManagerImpl.getInstance();

        // Instituts
        this.manager.afegirInstitut(new Instituto("I1", "EETAC"));
        this.manager.afegirInstitut(new Instituto("I2", "UAB"));

        // Estudiants
        this.manager.afegirEstudiant(new Estudiante("E1", "Izan", "I1"));
        this.manager.afegirEstudiant(new Estudiante("E2", "Anna", "I1"));
        this.manager.afegirEstudiant(new Estudiante("E3", "Marc", "I2"));

        // Operacions
        this.manager.requerirOperacio(
                new Operacion("op1", "5 1 2 + 4 * + 3 -", null, "E1", "I1"));
        this.manager.requerirOperacio(
                new Operacion("op2", "3 2 +", null, "E2", "I1"));
        this.manager.requerirOperacio(
                new Operacion("op3", "4 2 *", null, "E3", "I2"));
    }

    @After
    public void tearDown() {
        this.manager.clear();
        MathManagerImpl.resetInstance();
    }

    // ── TEST 1: Processar operacions i comprovar resultats ────────────

    @Test
    public void testProcessarOperacions() throws Exception {
        Operacion op1 = manager.processarOperacio();
        Assert.assertEquals("op1", op1.getId());
        Assert.assertEquals(Double.valueOf(14.0), op1.getResultado());

        Operacion op2 = manager.processarOperacio();
        Assert.assertEquals("op2", op2.getId());
        Assert.assertEquals(Double.valueOf(5.0), op2.getResultado());
    }

    // ── TEST 2: Llistat per institut i per estudiant ──────────────────

    @Test
    public void testLlistatPerInstitutIEstudiant() throws Exception {
        manager.processarOperacio();
        manager.processarOperacio();
        manager.processarOperacio();

        List<Operacion> opsI1 = manager.llistatOperacionsPerInstitut("I1");
        Assert.assertEquals(2, opsI1.size());

        List<Operacion> opsI2 = manager.llistatOperacionsPerInstitut("I2");
        Assert.assertEquals(1, opsI2.size());

        List<Operacion> opsE1 = manager.llistatOperacionsPerEstudiant("E1");
        Assert.assertEquals(1, opsE1.size());
        Assert.assertEquals("op1", opsE1.get(0).getId());
    }

    // ── TEST 3: Ranking d'instituts per operacions ────────────────────

    @Test
    public void testRankingInstituts() throws Exception {
        manager.processarOperacio();
        manager.processarOperacio();
        manager.processarOperacio();

        List<Instituto> ranking = manager.llistatInstitutsPorOperacions();
        Assert.assertEquals(2, ranking.size());
        Assert.assertEquals("I1", ranking.get(0).getId()); // EETAC té 2 ops
        Assert.assertEquals("I2", ranking.get(1).getId()); // UAB té 1 op
    }

    // ── TEST 4: Validacions ───────────────────────────────────────────

    @Test
    public void testValidacions() throws Exception {
        // Institut no existeix
        try {
            manager.afegirEstudiant(new Estudiante("E9", "Test", "I_NOEXISTEIX"));
            Assert.fail("Hauria de llançar excepció");
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage().contains("Institut no existeix"));
        }

        // Estudiant no existeix
        try {
            manager.requerirOperacio(
                    new Operacion("op9", "2 2 +", null, "E_NOEXISTEIX", "I1"));
            Assert.fail("Hauria de llançar excepció");
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage().contains("Estudiant no existeix"));
        }

        // Cua buida
        manager.processarOperacio();
        manager.processarOperacio();
        manager.processarOperacio();
        try {
            manager.processarOperacio();
            Assert.fail("Hauria de llançar excepció");
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage().contains("No hi ha operacions pendents"));
        }
    }
}