package manager;

import components.ReversePolishNotation;
import components.ReversePolishNotationImpl;
import models.Estudiante;
import models.Instituto;
import models.Operacion;
import org.apache.log4j.Logger;

import java.util.*;

public class MathManagerImpl implements MathManager {

    private static final Logger logger = Logger.getLogger(MathManagerImpl.class);
    private static MathManager instance;

    private final Map<String, Instituto> instituts;
    private final Map<String, Estudiante> estudiants;
    private final Queue<Operacion> coadaPendent;
    private final List<Operacion> historial;
    private final ReversePolishNotation rpn;

    private MathManagerImpl() {
        instituts = new HashMap<>();
        estudiants = new HashMap<>();
        coadaPendent = new LinkedList<>();
        historial = new ArrayList<>();
        rpn = new ReversePolishNotationImpl();
    }

    public static synchronized MathManager getInstance() {
        if (instance == null) {
            instance = new MathManagerImpl();
            logger.info("MathManagerImpl - nova instància creada (Singleton)");
        }
        return instance;
    }
    public static synchronized void resetInstance() {
        instance = null;
        logger.info("MathManagerImpl - instància resetejada");
    }

    @Override
    public void afegirInstitut(Instituto instituto) {
        logger.info("afegirInstitut - INICI - id=" + instituto.getId()
                + " nom=" + instituto.getNombre());
        instituts.put(instituto.getId(), instituto);
        logger.info("afegirInstitut - FI - total=" + instituts.size());
    }

    @Override
    public void afegirEstudiant(Estudiante estudiante) throws Exception {
        logger.info("afegirEstudiant - INICI - id=" + estudiante.getId()
                + " nom=" + estudiante.getNombre());

        if (!instituts.containsKey(estudiante.getIdInstituto())) {
            logger.error("afegirEstudiant - ERROR: institut no existeix id="
                    + estudiante.getIdInstituto());
            throw new Exception("Institut no existeix: " + estudiante.getIdInstituto());
        }

        estudiants.put(estudiante.getId(), estudiante);
        logger.info("afegirEstudiant - FI - total=" + estudiants.size());
    }

    @Override
    public void requerirOperacio(Operacion operacion) throws Exception {
        logger.info("requerirOperacio - INICI - id=" + operacion.getId()
                + " idEstudiant=" + operacion.getIdEstudiante());

        if (!estudiants.containsKey(operacion.getIdEstudiante())) {
            logger.error("requerirOperacio - ERROR: estudiant no existeix id="
                    + operacion.getIdEstudiante());
            throw new Exception("Estudiant no existeix: " + operacion.getIdEstudiante());
        }

        operacion.setResultado(null);
        coadaPendent.add(operacion);

        logger.info("requerirOperacio - FI - pendents=" + coadaPendent.size());
    }

    @Override
    public Operacion processarOperacio() throws Exception {
        logger.info("processarOperacio - INICI - pendents=" + coadaPendent.size());

        if (coadaPendent.isEmpty()) {
            logger.error("processarOperacio - ERROR: no hi ha operacions pendents");
            throw new Exception("No hi ha operacions pendents de processar");
        }

        Operacion op = coadaPendent.poll();
        Double resultat = rpn.calcular(op.getExpression());
        op.setResultado(resultat);
        historial.add(op);

        logger.info("processarOperacio - FI - id=" + op.getId()
                + " resultat=" + resultat);
        return op;
    }

    @Override
    public List<Operacion> llistatOperacionsPerInstitut(String idInstituto) throws Exception {
        logger.info("llistatOperacionsPerInstitut - INICI - id=" + idInstituto);

        if (!instituts.containsKey(idInstituto)) {
            logger.error("llistatOperacionsPerInstitut - ERROR: institut no existeix");
            throw new Exception("Institut no existeix: " + idInstituto);
        }

        List<Operacion> resultat = new ArrayList<>();
        for (Operacion op : historial) {
            Estudiante est = estudiants.get(op.getIdEstudiante());
            if (est != null && est.getIdInstituto().equals(idInstituto)) {
                resultat.add(op);
            }
        }

        logger.info("llistatOperacionsPerInstitut - FI - total=" + resultat.size());
        return resultat;
    }

    @Override
    public List<Operacion> llistatOperacionsPerEstudiant(String idEstudiante) throws Exception {
        logger.info("llistatOperacionsPerEstudiant - INICI - id=" + idEstudiante);

        if (!estudiants.containsKey(idEstudiante)) {
            logger.error("llistatOperacionsPerEstudiant - ERROR: estudiant no existeix");
            throw new Exception("Estudiant no existeix: " + idEstudiante);
        }

        List<Operacion> resultat = new ArrayList<>();
        for (Operacion op : historial) {
            if (op.getIdEstudiante().equals(idEstudiante)) {
                resultat.add(op);
            }
        }

        logger.info("llistatOperacionsPerEstudiant - FI - total=" + resultat.size());
        return resultat;
    }

    @Override
    public List<Instituto> llistatInstitutsPorOperacions() {
        logger.info("llistatInstitutsPorOperacions - INICI");

        Map<String, Integer> comptador = new HashMap<>();
        for (String id : instituts.keySet()) {
            comptador.put(id, 0);
        }
        for (Operacion op : historial) {
            Estudiante est = estudiants.get(op.getIdEstudiante());
            if (est != null && comptador.containsKey(est.getIdInstituto())) {
                comptador.put(est.getIdInstituto(),
                        comptador.get(est.getIdInstituto()) + 1);
            }
        }

        List<Instituto> resultat = new ArrayList<>(instituts.values());
        Collections.sort(resultat, new Comparator<Instituto>() {
            @Override
            public int compare(Instituto i1, Instituto i2) {
                return comptador.get(i2.getId()) - comptador.get(i1.getId());
            }
        });

        logger.info("llistatInstitutsPorOperacions - FI - total=" + resultat.size());
        return resultat;
    }

    @Override
    public void clear() {
        instituts.clear();
        estudiants.clear();
        coadaPendent.clear();
        historial.clear();
        logger.info("clear - totes les estructures netes");
    }
}