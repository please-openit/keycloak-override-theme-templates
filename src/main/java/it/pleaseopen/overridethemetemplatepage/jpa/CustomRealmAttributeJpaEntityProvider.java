package it.pleaseopen.overridethemetemplatepage.jpa;

import org.keycloak.connections.jpa.entityprovider.JpaEntityProvider;
import org.keycloak.models.KeycloakSession;

import java.util.Collections;
import java.util.List;


public class CustomRealmAttributeJpaEntityProvider implements JpaEntityProvider {

    private KeycloakSession session;

    public CustomRealmAttributeJpaEntityProvider(KeycloakSession session) {this.session = session;}


    @Override
    public List<Class<?>> getEntities() {
        return Collections.<Class<?>>singletonList(CustomRealmAttributeEntity.class);
    }

    @Override
    public String getChangelogLocation() {
        return "META-INF/custom-realm-attribute-changelog.xml";
    }

    @Override
    public String getFactoryId() {
        return CustomRealmAttributeJpaEntityProviderFactory.ID;
    }

    @Override
    public void close() {

    }
}
