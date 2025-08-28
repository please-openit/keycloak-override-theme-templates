package it.pleaseopen.overridethemetemplatepage.freemarker;

import freemarker.cache.MultiTemplateLoader;
import freemarker.cache.StringTemplateLoader;
import freemarker.cache.TemplateLoader;
import freemarker.cache.URLTemplateLoader;
import it.pleaseopen.overridethemetemplatepage.jpa.CustomRealmAttributeEntity;
import jakarta.persistence.EntityManager;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.theme.FreeMarkerException;
import org.keycloak.theme.KeycloakSanitizerMethod;
import org.keycloak.theme.Theme;
import org.keycloak.theme.freemarker.FreeMarkerProvider;
import freemarker.core.HTMLOutputFormat;
import freemarker.template.Configuration;
import freemarker.template.Template;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RealmAttributeFreeMarkerProvider implements FreeMarkerProvider {
    private final ConcurrentHashMap<String, Template> cache;
    private final KeycloakSanitizerMethod kcSanitizeMethod;
    private final KeycloakSession keycloakSession;
    private EntityManager entityManager;

    public RealmAttributeFreeMarkerProvider(KeycloakSession session, ConcurrentHashMap<String, Template> cache, KeycloakSanitizerMethod kcSanitizeMethod, EntityManager em) {
        this.cache = cache;
        this.kcSanitizeMethod = kcSanitizeMethod;
        this.keycloakSession = session;
        this.entityManager = em;
    }

    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public String processTemplate(Object data, String templateName, Theme theme) throws FreeMarkerException {
        if (data instanceof Map) {
            ((Map)data).put("kcSanitize", kcSanitizeMethod);
        }

        try {
            Template template;
            if (cache != null) {
                String key = theme.getType().toString().toLowerCase() + "/" + theme.getName() + "/" + templateName;
                template = cache.get(key);
                if (template == null) {
                    template = getTemplate(templateName, theme);
                    if (cache.putIfAbsent(key, template) != null) {
                        template = cache.get(key);
                    }
                }
            } else {
                template = getTemplate(templateName, theme);
            }

            Writer out = new StringWriter();
            template.process(data, out);
            return out.toString();
        } catch (Exception e) {
            throw new FreeMarkerException("Failed to process template " + templateName, e);
        }
    }

    private Template getTemplate(String templateName, Theme theme) throws IOException {
        Configuration cfg = new Configuration();

        // Assume *.ftl files are html.  This lets freemarker know how to
        // sanitize and prevent XSS attacks.
        if (templateName.toLowerCase().endsWith(".ftl")) {
            cfg.setOutputFormat(HTMLOutputFormat.INSTANCE);
        }

        List<TemplateLoader> loaders = new ArrayList<>();
        StringTemplateLoader stringLoader = new StringTemplateLoader();

        RealmModel realmModel = keycloakSession.getContext().getRealm();

        //List<CustomRealmAttributeEntity> customRealmAttributeEntities = getService().getForRealm();

        List<CustomRealmAttributeEntity> customRealmAttributeEntities = entityManager.createQuery("select t from CustomRealmAttributeEntity t where t.realmId = :realmId").setParameter("realmId", realmModel.getId()).getResultList();

        for(CustomRealmAttributeEntity customRealmAttributeEntity : customRealmAttributeEntities) {

        //for(Map.Entry<String, String> attribute : keycloakSession.getContext().getRealm().getAttributes().entrySet()){
            if(customRealmAttributeEntity.getAttrKey().startsWith("theme.template.")){
                stringLoader.putTemplate(customRealmAttributeEntity.getAttrKey().replace("theme.template.", ""), customRealmAttributeEntity.getAttrValue());
            }
        }

        loaders.add(stringLoader);
        loaders.add(new ThemeTemplateLoader(theme));

        MultiTemplateLoader multiTemplateLoader = new MultiTemplateLoader(loaders.toArray(new TemplateLoader[loaders.size()]));
        multiTemplateLoader.setSticky(false);
        cfg.setTemplateLoader(multiTemplateLoader);
        return cfg.getTemplate(templateName, "UTF-8");
    }
    static class ThemeTemplateLoader extends URLTemplateLoader {
        private Theme theme;
        public ThemeTemplateLoader(Theme theme) {
            this.theme = theme;
        }

        @Override
        protected URL getURL(String name) {
            try {
                return theme.getTemplate(name);
            } catch (IOException e) {
                return null;
            }
        }
    }

    @Override
    public void close() { }
}
