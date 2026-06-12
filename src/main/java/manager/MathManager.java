package manager;

import models.Estudiante;
import models.Instituto;
import models.Operacion;

import java.util.List;

public interface MathManager {

    void afegirInstitut(Instituto instituto);

    void afegirEstudiant(Estudiante estudiante) throws Exception;

    void requerirOperacio(Operacion operacion) throws Exception;

    Operacion processarOperacio() throws Exception;

    List<Operacion> llistatOperacionsPerInstitut(String idInstituto) throws Exception;

    List<Operacion> llistatOperacionsPerEstudiant(String idEstudiante) throws Exception;

    List<Instituto> llistatInstitutsPorOperacions();

    void clear();
}