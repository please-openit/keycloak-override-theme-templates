# Keycloak - override theme pages

*By please-open.it*

## Custom realm attributes

### APIs

GET /admin/realms/master/custom-realm-attribute

GET /admin/realms/master/custom-realm-attribute/{key}

POST /admin/realms/master/custom-realm-attribute

DELETE /admin/realms/master/custom-realm-attribute/{key}


Needs "manage-realm" role.

## Override a page

A realm attribute with a key that starts with "theme.template." with the template name.

IE : theme.template.login.ftl
