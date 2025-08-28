package it.pleaseopen.overridethemetemplatepage.freemarker;

import jakarta.persistence.EntityManager;
import org.keycloak.Config;
import org.keycloak.connections.jpa.JpaConnectionProvider;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.theme.freemarker.FreeMarkerProvider;
import org.keycloak.theme.freemarker.FreeMarkerProviderFactory;

import freemarker.template.Template;
import org.keycloak.theme.KeycloakSanitizerMethod;

import java.util.concurrent.ConcurrentHashMap;

public class RealmAttributeFreeMarkerProviderFactory implements FreeMarkerProviderFactory {

    private RealmAttributeFreeMarkerProvider provider;
    private static ConcurrentHashMap<String, Template> cache;
    private static KeycloakSanitizerMethod kcSanitizeMethod;


    @Override
    public FreeMarkerProvider create(KeycloakSession keycloakSession) {
        EntityManager em = keycloakSession.getProvider(JpaConnectionProvider.class).getEntityManager();
        if (provider == null) {
            synchronized (this) {
                if (provider == null) {
                    if (Config.scope("theme").getBoolean("cacheTemplates", true)) {
                        cache = new ConcurrentHashMap<>();
                    }
                    kcSanitizeMethod = new KeycloakSanitizerMethod();
                    provider = new RealmAttributeFreeMarkerProvider(keycloakSession, cache, kcSanitizeMethod, em);
                }
            }
        }else{
            provider.setEntityManager(em);
        }
        return provider;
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
        return "realmattrfreemarkerprovider";
    }
}
