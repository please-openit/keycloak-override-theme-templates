package it.pleaseopen.overridethemetemplatepage.resource;

import it.pleaseopen.overridethemetemplatepage.jpa.CustomRealmAttributeEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.keycloak.authorization.util.Tokens;
import org.keycloak.connections.jpa.JpaConnectionProvider;
import org.keycloak.models.ClientModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.services.managers.AppAuthManager;
import org.keycloak.services.resources.admin.AdminAuth;
import org.keycloak.services.resources.admin.AdminEventBuilder;
import org.keycloak.services.resources.admin.ext.AdminRealmResourceProvider;
import org.keycloak.services.resources.admin.fgap.AdminPermissionEvaluator;

import java.util.HashMap;
import java.util.List;

public class CustomRealmAttributeResource extends AdminAuth implements AdminRealmResourceProvider {

    private KeycloakSession session;

    @PersistenceContext
    protected EntityManager em;

    @Context
    UriInfo uriInfo;

    public CustomRealmAttributeResource(KeycloakSession session) {
        super(session.getContext().getRealm(),
                Tokens.getAccessToken(session),
                new AppAuthManager.BearerTokenAuthenticator(session).authenticate().getUser(),
                session.getContext().getClient());

        this.session = session;}

    @DELETE
    public Response deleteRealmAttribute(@Context UriInfo uriInfo, @PathParam("key") String key ) {
        RealmModel realmModel = session.getContext().getRealm();
        ClientModel clientModel = null;
        if(realmModel.getName().equals("master")){
            clientModel = session.clients().getClientByClientId(realmModel, "master-realm");
        }else {
            clientModel = session.clients().getClientByClientId(realmModel, "realm-management");
        }

        if(!hasAppRole(clientModel, "manage-realm")){
            return Response.status(Response.Status.FORBIDDEN).build();
        }
        EntityManager em = session.getProvider(JpaConnectionProvider.class).getEntityManager();
        List<CustomRealmAttributeEntity> customRealmAttributeEntities = em.createQuery("select t from CustomRealmAttributeEntity t where t.attrKey = :key and t.realmId = :realmId").setParameter("key", key).setParameter("realmId", realmModel.getId()).getResultList();
        em.remove(customRealmAttributeEntities);
        return Response.ok().build();
    }

    @GET
    @Path("/{key}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRealmAttribute(@Context UriInfo uriInfo, @PathParam("key") String key) {
        RealmModel realmModel = session.getContext().getRealm();
        ClientModel clientModel = null;
        if(realmModel.getName().equals("master")){
            clientModel = session.clients().getClientByClientId(realmModel, "master-realm");
        }else {
            clientModel = session.clients().getClientByClientId(realmModel, "realm-management");
        }

        if(!hasAppRole(clientModel, "manage-realm")){
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        EntityManager em = session.getProvider(JpaConnectionProvider.class).getEntityManager();
        List<CustomRealmAttributeEntity> customRealmAttributeEntities = em.createQuery("select t from CustomRealmAttributeEntity t where t.attrKey = :key and t.realmId = :realmId").setParameter("key", key).setParameter("realmId", realmModel.getId()).getResultList();
        if(!customRealmAttributeEntities.isEmpty()){
            return Response.ok(customRealmAttributeEntities.get(0)).build();
        }
        return Response.ok().build();
    }

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRealmAttributes(@Context UriInfo uriInfo){
        RealmModel realmModel = session.getContext().getRealm();
        ClientModel clientModel = null;
        if(realmModel.getName().equals("master")){
            clientModel = session.clients().getClientByClientId(realmModel, "master-realm");
        }else {
            clientModel = session.clients().getClientByClientId(realmModel, "realm-management");
        }

        if(!hasAppRole(clientModel, "manage-realm")){
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        EntityManager em = session.getProvider(JpaConnectionProvider.class).getEntityManager();
        List<CustomRealmAttributeEntity> customRealmAttributeEntities = em.createQuery("select t from CustomRealmAttributeEntity t where t.realmId = :realmId").setParameter("realmId", realmModel.getId()).getResultList();
        return Response.ok(customRealmAttributeEntities).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/")
    public Response createRealmAttribute(@Context UriInfo uriInfo, HashMap<String, String> customRealmAttributeInput) {
        RealmModel realmModel = session.getContext().getRealm();
        ClientModel clientModel = null;
        if(realmModel.getName().equals("master")){
            clientModel = session.clients().getClientByClientId(realmModel, "master-realm");
        }else {
            clientModel = session.clients().getClientByClientId(realmModel, "realm-management");
        }

        if(!hasAppRole(clientModel, "manage-realm")){
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        EntityManager em = session.getProvider(JpaConnectionProvider.class).getEntityManager();
        customRealmAttributeInput.forEach((key, value) -> {
            List<CustomRealmAttributeEntity> customRealmAttributeEntities = em.createQuery("select t from CustomRealmAttributeEntity t where t.attrKey = :key and t.realmId = :realmId").setParameter("key", key).setParameter("realmId", realmModel.getId()).getResultList();
            em.remove(customRealmAttributeEntities);
            em.persist(new CustomRealmAttributeEntity(realmModel.getId(), key, value));
        });
        return Response.created(uriInfo.getAbsolutePath()).build();
    }



    @Override
    public void close() {

    }

    @Override
    public Object getResource(KeycloakSession keycloakSession, RealmModel realmModel, AdminPermissionEvaluator adminPermissionEvaluator, AdminEventBuilder adminEventBuilder) {
        return this;
    }
}
