package models;

public class Estudiante {
    private String id;
    private String nombre;
    private String idInstituto;

    public Estudiante() {}

    public Estudiante(String id, String nombre, String idInstituto) {
        this.id = id;
        this.nombre = nombre;
        this.idInstituto = idInstituto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getIdInstituto() { return idInstituto; }
    public void setIdInstituto(String idInstituto) { this.idInstituto = idInstituto; }
}