package it.pleaseopen.overridethemetemplatepage.jpa;

import org.keycloak.Config;
import org.keycloak.connections.jpa.entityprovider.JpaEntityProvider;
import org.keycloak.connections.jpa.entityprovider.JpaEntityProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

public class CustomRealmAttributeJpaEntityProviderFactory implements JpaEntityProviderFactory {

    static String ID= "custom-realm-attribute";
    @Override
    public JpaEntityProvider create(KeycloakSession keycloakSession) {
        return new CustomRealmAttributeJpaEntityProvider(keycloakSession);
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
