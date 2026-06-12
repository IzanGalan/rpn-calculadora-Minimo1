package services;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import manager.MathManager;
import manager.MathManagerImpl;
import models.Estudiante;
import models.Instituto;
import models.Operacion;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Api(value = "/Math", description = "Endpoint de la calculadora RPN")
@Path("/Math")
public class MathService {

    private final MathManager manager;

    public MathService() {
        this.manager = MathManagerImpl.getInstance();
    }

    // ── INSTITUTS ─────────────────────────────────────────────────────

    @POST
    @ApiOperation(value = "Afegir un nou institut")
    @Path("/institut")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response afegirInstitut(Instituto instituto) {
        manager.afegirInstitut(instituto);
        return Response.status(201).build();
    }

    // ── ESTUDIANTS ────────────────────────────────────────────────────

    @POST
    @ApiOperation(value = "Afegir un nou estudiant")
    @Path("/estudiant")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response afegirEstudiant(Estudiante estudiante) {
        try {
            manager.afegirEstudiant(estudiante);
            return Response.status(201).build();
        } catch (Exception e) {
            return Response.status(409).entity(e.getMessage()).build();
        }
    }

    // ── OPERACIONS ────────────────────────────────────────────────────

    @POST
    @ApiOperation(value = "Enviar una operació a la cua")
    @Path("/operacio")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response requerirOperacio(Operacion operacion) {
        try {
            manager.requerirOperacio(operacion);
            return Response.status(201).build();
        } catch (Exception e) {
            return Response.status(409).entity(e.getMessage()).build();
        }
    }

    @PUT
    @ApiOperation(value = "Processar la següent operació de la cua")
    @Path("/operacio/processar")
    @Produces(MediaType.APPLICATION_JSON)
    public Response processarOperacio() {
        try {
            Operacion op = manager.processarOperacio();
            return Response.status(200).entity(op).build();
        } catch (Exception e) {
            return Response.status(404).entity(e.getMessage()).build();
        }
    }

    // ── CONSULTES ─────────────────────────────────────────────────────

    @GET
    @ApiOperation(value = "Llistat d'operacions per estudiant")
    @Path("/estudiant/{idEstudiant}/operacions")
    @Produces(MediaType.APPLICATION_JSON)
    public Response operacionsPerEstudiant(
            @PathParam("idEstudiant") String idEstudiant) {
        try {
            List<Operacion> llista = manager.llistatOperacionsPerEstudiant(idEstudiant);
            GenericEntity<List<Operacion>> entity =
                    new GenericEntity<List<Operacion>>(llista) {};
            return Response.status(200).entity(entity).build();
        } catch (Exception e) {
            return Response.status(404).entity(e.getMessage()).build();
        }
    }

    @GET
    @ApiOperation(value = "Llistat d'operacions per institut")
    @Path("/institut/{idInstitut}/operacions")
    @Produces(MediaType.APPLICATION_JSON)
    public Response operacionsPerInstitut(
            @PathParam("idInstitut") String idInstitut) {
        try {
            List<Operacion> llista = manager.llistatOperacionsPerInstitut(idInstitut);
            GenericEntity<List<Operacion>> entity =
                    new GenericEntity<List<Operacion>>(llista) {};
            return Response.status(200).entity(entity).build();
        } catch (Exception e) {
            return Response.status(404).entity(e.getMessage()).build();
        }
    }

    @GET
    @ApiOperation(value = "Llistat d'instituts ordenats per nombre d'operacions")
    @Path("/instituts/ranking")
    @Produces(MediaType.APPLICATION_JSON)
    public Response rankingInstituts() {
        List<Instituto> llista = manager.llistatInstitutsPorOperacions();
        GenericEntity<List<Instituto>> entity =
                new GenericEntity<List<Instituto>>(llista) {};
        return Response.status(200).entity(entity).build();
    }
}