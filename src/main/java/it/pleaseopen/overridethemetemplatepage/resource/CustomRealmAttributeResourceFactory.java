package it.pleaseopen.overridethemetemplatepage.resource;

import org.keycloak.Config;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.services.resources.admin.ext.AdminRealmResourceProvider;
import org.keycloak.services.resources.admin.ext.AdminRealmResourceProviderFactory;

public class CustomRealmAttributeResourceFactory implements AdminRealmResourceProviderFactory {

    public static final String ID = "custom-realm-attribute";


    @Override
    public AdminRealmResourceProvider create(KeycloakSession keycloakSession) {
        return new CustomRealmAttributeResource(keycloakSession);
    }

    @Override
    public void init(Config.Scope scope) {

    }

    @Override
    public void postInit(KeycloakSessionFactory keycloakSessionFactory) {

    }

    @Override
    public void close() {

    }

    @Override
    public String getId() {
        return ID;
    }
}
